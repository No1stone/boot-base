package com.origemite.lib.pqc.hybrid;

import com.origemite.lib.pqc.kem.JdkMlKemAdapter;
import com.origemite.lib.pqc.kem.MlKemParameter;
import com.origemite.lib.pqc.kem.PqcKemPort;
import com.origemite.lib.pqc.support.PqcKeyPair;
import com.origemite.lib.pqc.symmetric.AesGcmEncryptionAdapter;
import com.origemite.lib.pqc.symmetric.SymmetricEncryptionPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

class JdkMlKemAesGcmHybridAdapterTest {

    private final PqcKemPort kemPort = spy(new JdkMlKemAdapter());
    private final SymmetricEncryptionPort symmetricPort = spy(new AesGcmEncryptionAdapter());
    private final PqcHybridEncryptionPort hybridPort =
            new JdkMlKemAesGcmHybridAdapter(kemPort, symmetricPort);

    @Test
    @DisplayName("ML-KEM + AES-GCM seal/open 왕복이 성공한다")
    void sealAndOpen_roundTrip() {
        MlKemParameter parameter = MlKemParameter.recommended();
        PqcKeyPair keyPair = kemPort.generateKeyPair(parameter);
        byte[] plaintext = "confidential-payload".getBytes(StandardCharsets.UTF_8);

        SealedPayload sealed = hybridPort.seal(keyPair.publicKey(), plaintext, parameter);
        byte[] opened = hybridPort.open(keyPair.privateKey(), sealed, parameter);

        assertThat(sealed.nonce()).hasSize(12);
        assertThat(sealed.encapsulation()).isNotEmpty();
        assertThat(sealed.ciphertext()).isNotEmpty();
        assertThat(opened).isEqualTo(plaintext);
    }

    @Test
    @DisplayName("하이브리드는 주입된 KEM·AES Port를 호출한다")
    void sealAndOpen_delegatesToInjectedPorts() {
        MlKemParameter parameter = MlKemParameter.recommended();
        PqcKeyPair keyPair = kemPort.generateKeyPair(parameter);
        byte[] plaintext = "delegate-check".getBytes(StandardCharsets.UTF_8);

        SealedPayload sealed = hybridPort.seal(keyPair.publicKey(), plaintext, parameter);
        hybridPort.open(keyPair.privateKey(), sealed, parameter);

        verify(kemPort).encapsulate(eq(keyPair.publicKey()), eq(parameter));
        verify(kemPort).decapsulate(eq(keyPair.privateKey()), eq(sealed.encapsulation()), eq(parameter));
        verify(symmetricPort).encrypt(any(byte[].class), eq(plaintext));
        verify(symmetricPort).decrypt(any(byte[].class), any(byte[].class));
    }
}
