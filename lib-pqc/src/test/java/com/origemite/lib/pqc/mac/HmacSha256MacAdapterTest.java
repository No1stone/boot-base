package com.origemite.lib.pqc.mac;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class HmacSha256MacAdapterTest {

    private final MacPort port = new HmacSha256MacAdapter();

    @Test
    @DisplayName("HMAC-SHA256 서명 검증이 성공한다")
    void signAndVerify() {
        byte[] key = "shared-secret-key-32bytes!!!!!!!!".getBytes(StandardCharsets.UTF_8);
        byte[] message = "header.payload".getBytes(StandardCharsets.UTF_8);

        byte[] mac = port.sign(key, message);
        assertThat(port.verify(key, message, mac)).isTrue();
        assertThat(port.verify(key, "tampered".getBytes(StandardCharsets.UTF_8), mac)).isFalse();
    }
}
