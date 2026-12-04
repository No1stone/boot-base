package com.origemite.lib.pqc.password;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class Pbkdf2PasswordHashAdapterTest {

    private final PasswordHashPort port = new Pbkdf2PasswordHashAdapter();

    @Test
    @DisplayName("솔트 포함 해시 검증이 성공하고 잘못된 비밀번호는 실패한다")
    void hashAndMatches() {
        char[] password = "secret-pass".toCharArray();
        String encoded = port.hash(password);

        assertThat(encoded).startsWith("pbkdf2-sha256$");
        assertThat(port.matches("secret-pass".toCharArray(), encoded)).isTrue();
        assertThat(port.matches("wrong".toCharArray(), encoded)).isFalse();
    }

    @Test
    @DisplayName("페퍼가 다르면 검증에 실패한다")
    void pepperMatters() {
        char[] password = "secret-pass".toCharArray();
        byte[] pepper = "server-pepper".getBytes(StandardCharsets.UTF_8);
        String encoded = port.hash(password, pepper);

        assertThat(port.matches(password, pepper, encoded)).isTrue();
        assertThat(port.matches(password, "other".getBytes(StandardCharsets.UTF_8), encoded)).isFalse();
        assertThat(port.matches(password, encoded)).isFalse();
    }
}
