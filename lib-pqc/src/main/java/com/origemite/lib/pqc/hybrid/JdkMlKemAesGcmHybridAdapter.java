package com.origemite.lib.pqc.hybrid;

import com.origemite.lib.pqc.kem.EncapsulationResult;
import com.origemite.lib.pqc.kem.MlKemParameter;
import com.origemite.lib.pqc.kem.PqcKemPort;
import com.origemite.lib.pqc.symmetric.SymmetricEncryptionPort;

import java.util.Arrays;

/**
 * ML-KEM({@link PqcKemPort})과 AES-GCM({@link SymmetricEncryptionPort})을 조합하는 하이브리드 Adapter.
 * <p>
 * 암호 연산은 주입된 Port에 위임한다. 이 클래스는 실행 순서와
 * {@link SealedPayload} ↔ AES wire 형식({@code nonce(12) || ciphertext+tag}) 변환만 담당한다.
 * <p>
 * 현재는 ML-KEM shared secret 앞 32바이트를 AES-256 키로 <strong>직접</strong> 사용한다.
 * {@link PqcKemPort} 주석의 KDF 권고와는 다르며, 이번 리팩터에서 KDF를 추가하지 않았다.
 */
public class JdkMlKemAesGcmHybridAdapter implements PqcHybridEncryptionPort {

    /** {@link com.origemite.lib.pqc.symmetric.AesGcmEncryptionAdapter} wire 형식의 nonce 길이. */
    private static final int AES_GCM_NONCE_BYTES = 12;
    private static final int AES_KEY_BYTES = 32;

    private final PqcKemPort kemPort;
    private final SymmetricEncryptionPort symmetricEncryptionPort;

    public JdkMlKemAesGcmHybridAdapter(PqcKemPort kemPort, SymmetricEncryptionPort symmetricEncryptionPort) {
        this.kemPort = kemPort;
        this.symmetricEncryptionPort = symmetricEncryptionPort;
    }

    @Override
    public SealedPayload seal(byte[] recipientPublicKey, byte[] plaintext, MlKemParameter parameter) {
        EncapsulationResult encapsulated = kemPort.encapsulate(recipientPublicKey, parameter);
        byte[] aesKey = requireAesKey(encapsulated.sharedSecret());
        try {
            byte[] blob = symmetricEncryptionPort.encrypt(aesKey, plaintext);
            return toSealedPayload(encapsulated.encapsulation(), blob);
        } finally {
            Arrays.fill(aesKey, (byte) 0);
        }
    }

    @Override
    public byte[] open(byte[] recipientPrivateKey, SealedPayload payload, MlKemParameter parameter) {
        byte[] sharedSecret = kemPort.decapsulate(recipientPrivateKey, payload.encapsulation(), parameter);
        byte[] aesKey = requireAesKey(sharedSecret);
        try {
            byte[] blob = toAesWireBlob(payload);
            return symmetricEncryptionPort.decrypt(aesKey, blob);
        } finally {
            Arrays.fill(aesKey, (byte) 0);
            Arrays.fill(sharedSecret, (byte) 0);
        }
    }

    /**
     * AES Adapter 출력 {@code nonce || ciphertext+tag} → {@link SealedPayload}의 분리 필드.
     * 형식 변환의 단일 진입점(seal 경로).
     */
    private static SealedPayload toSealedPayload(byte[] encapsulation, byte[] aesWireBlob) {
        if (aesWireBlob == null || aesWireBlob.length <= AES_GCM_NONCE_BYTES) {
            throw new IllegalStateException("AES-GCM wire blob too short for SealedPayload");
        }
        byte[] nonce = Arrays.copyOfRange(aesWireBlob, 0, AES_GCM_NONCE_BYTES);
        byte[] ciphertext = Arrays.copyOfRange(aesWireBlob, AES_GCM_NONCE_BYTES, aesWireBlob.length);
        return new SealedPayload(encapsulation, nonce, ciphertext);
    }

    /**
     * {@link SealedPayload} → AES Adapter 입력 {@code nonce || ciphertext+tag}.
     * 형식 변환의 단일 진입점(open 경로).
     */
    private static byte[] toAesWireBlob(SealedPayload payload) {
        byte[] nonce = payload.nonce();
        byte[] ciphertext = payload.ciphertext();
        if (nonce.length != AES_GCM_NONCE_BYTES) {
            throw new IllegalArgumentException("SealedPayload nonce must be " + AES_GCM_NONCE_BYTES + " bytes");
        }
        byte[] blob = new byte[nonce.length + ciphertext.length];
        System.arraycopy(nonce, 0, blob, 0, nonce.length);
        System.arraycopy(ciphertext, 0, blob, nonce.length, ciphertext.length);
        return blob;
    }

    private static byte[] requireAesKey(byte[] sharedSecret) {
        if (sharedSecret == null || sharedSecret.length < AES_KEY_BYTES) {
            throw new IllegalStateException("ML-KEM shared secret too short for AES-256");
        }
        return Arrays.copyOf(sharedSecret, AES_KEY_BYTES);
    }
}
