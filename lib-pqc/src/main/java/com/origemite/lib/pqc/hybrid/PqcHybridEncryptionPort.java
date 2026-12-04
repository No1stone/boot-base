package com.origemite.lib.pqc.hybrid;

import com.origemite.lib.pqc.kem.MlKemParameter;

/**
 * ML-KEM + AES-GCM 하이브리드 암호 계약.
 * <p>
 * 알고리즘 연산은 {@code PqcKemPort} / {@code SymmetricEncryptionPort}에 두고,
 * 구현체는 조합·순서·{@link SealedPayload} 형식만 관리한다.
 * <p>
 * 현재 기본 Adapter는 shared secret 32B를 AES-256 키로 직접 사용한다(별도 KDF 없음).
 */
public interface PqcHybridEncryptionPort {

    SealedPayload seal(byte[] recipientPublicKey, byte[] plaintext, MlKemParameter parameter);

    byte[] open(byte[] recipientPrivateKey, SealedPayload payload, MlKemParameter parameter);
}
