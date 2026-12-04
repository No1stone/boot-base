package com.origemite.lib.pqc.symmetric;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import static org.assertj.core.api.Assertions.assertThat;

class AesGcmEncryptionAdapterTest {

    private final SymmetricEncryptionPort port = new AesGcmEncryptionAdapter();

    @Test
    @DisplayName("AES-GCM 암복호화 왕복이 성공한다")
    void encryptDecrypt_roundTrip() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        byte[] plaintext = "pii-data".getBytes(StandardCharsets.UTF_8);

        byte[] blob = port.encrypt(key, plaintext);
        assertThat(blob.length).isGreaterThan(12);
        assertThat(port.decrypt(key, blob)).isEqualTo(plaintext);
    }
}
