package com.origemite.lib.pqc.signature;

import com.origemite.lib.pqc.support.PqcKeyPair;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class JdkMlDsaAdapterTest {

    private final PqcSignaturePort signaturePort = new JdkMlDsaAdapter();

    @Test
    @DisplayName("ML-DSA-65 서명과 검증이 성공한다")
    void signAndVerify_roundTrip() {
        MlDsaParameter parameter = MlDsaParameter.ML_DSA_65;
        PqcKeyPair keyPair = signaturePort.generateKeyPair(parameter);
        byte[] message = "boot-base-lib-pqc".getBytes(StandardCharsets.UTF_8);

        byte[] signature = signaturePort.sign(keyPair.privateKey(), message, parameter);

        assertThat(signature).isNotEmpty();
        assertThat(signaturePort.verify(keyPair.publicKey(), message, signature, parameter)).isTrue();
        assertThat(signaturePort.verify(keyPair.publicKey(), "tampered".getBytes(StandardCharsets.UTF_8), signature, parameter))
                .isFalse();
    }
}
