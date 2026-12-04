package com.origemite.lib.pqc.signature;

import com.origemite.lib.pqc.support.PqcKeyPair;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class BcSlhDsaAdapterTest {

    private final PqcSlhDsaPort signaturePort = new BcSlhDsaAdapter();

    @Test
    @DisplayName("SLH-DSA-SHA2-128F 서명과 검증이 성공한다")
    void signAndVerify_roundTrip() {
        SlhDsaParameter parameter = SlhDsaParameter.SLH_DSA_SHA2_128F;
        PqcKeyPair keyPair = signaturePort.generateKeyPair(parameter);
        byte[] message = "boot-base-lib-pqc-slh".getBytes(StandardCharsets.UTF_8);

        byte[] signature = signaturePort.sign(keyPair.privateKey(), message, parameter);

        assertThat(signature).isNotEmpty();
        assertThat(signaturePort.verify(keyPair.publicKey(), message, signature, parameter)).isTrue();
        assertThat(signaturePort.verify(keyPair.publicKey(), "tampered".getBytes(StandardCharsets.UTF_8), signature, parameter))
                .isFalse();
    }
}
