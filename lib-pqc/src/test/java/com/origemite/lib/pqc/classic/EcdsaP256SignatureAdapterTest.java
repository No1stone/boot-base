package com.origemite.lib.pqc.classic;

import com.origemite.lib.pqc.support.PqcKeyPair;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class EcdsaP256SignatureAdapterTest {

    private final ClassicSignaturePort port = new EcdsaP256SignatureAdapter();

    @Test
    @DisplayName("ECDSA P-256 서명 검증이 성공한다")
    void signAndVerify() {
        PqcKeyPair keyPair = port.generateKeyPair();
        byte[] message = "jwt-payload".getBytes(StandardCharsets.UTF_8);

        byte[] signature = port.sign(keyPair.privateKey(), message);
        assertThat(port.verify(keyPair.publicKey(), message, signature)).isTrue();
        assertThat(port.verify(keyPair.publicKey(), "x".getBytes(StandardCharsets.UTF_8), signature)).isFalse();
    }
}
