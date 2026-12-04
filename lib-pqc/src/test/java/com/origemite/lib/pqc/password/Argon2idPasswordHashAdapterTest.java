package com.origemite.lib.pqc.password;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Argon2idPasswordHashAdapterTest {

    /** 단위 테스트용 낮은 비용. 운영 기본값(OWASP 최소)과 구분한다. 성능 수치가 아니다. */
    private static final Argon2idCostParameters TEST_COST = new Argon2idCostParameters(8 * 1024, 1, 1);

    private final PasswordHashPort port = new Argon2idPasswordHashAdapter(TEST_COST);

    @Test
    @DisplayName("정상 비밀번호는 검증되고 틀린 비밀번호는 실패한다")
    void hashAndMatches() {
        char[] password = "secret-pass".toCharArray();
        String encoded = port.hash(password);

        assertThat(encoded).startsWith("$argon2id$v=19$");
        assertThat(port.matches("secret-pass".toCharArray(), encoded)).isTrue();
        assertThat(port.matches("wrong".toCharArray(), encoded)).isFalse();
    }

    @Test
    @DisplayName("같은 비밀번호라도 솔트가 다르면 저장 문자열이 다르다")
    void randomSaltPerHash() {
        char[] password = "same-password".toCharArray();
        String first = port.hash(password);
        String second = port.hash(password);

        assertThat(first).isNotEqualTo(second);
        assertThat(port.matches(password, first)).isTrue();
        assertThat(port.matches(password, second)).isTrue();
    }

    @Test
    @DisplayName("저장 형식의 비용 파라미터와 솔트·해시가 왕복 검증된다")
    void encodedFormatRoundTrip() {
        String encoded = port.hash("round-trip".toCharArray());
        assertThat(encoded).matches("^\\$argon2id\\$v=19\\$m=\\d+,t=\\d+,p=\\d+\\$[A-Za-z0-9+/]+\\$[A-Za-z0-9+/]+$");
        assertThat(port.matches("round-trip".toCharArray(), encoded)).isTrue();
    }

    @Test
    @DisplayName("페퍼(secret)가 다르면 검증에 실패한다")
    void pepperAsArgon2Secret() {
        char[] password = "secret-pass".toCharArray();
        byte[] pepper = "server-pepper".getBytes(StandardCharsets.UTF_8);
        String encoded = port.hash(password, pepper);

        assertThat(port.matches(password, pepper, encoded)).isTrue();
        assertThat(port.matches(password, "other".getBytes(StandardCharsets.UTF_8), encoded)).isFalse();
        assertThat(port.matches(password, encoded)).isFalse();
    }

    @Test
    @DisplayName("손상·빈·PBKDF2 저장값은 예외를 던진다")
    void rejectsCorruptAndForeignFormats() {
        assertThatThrownBy(() -> port.matches("x".toCharArray(), ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> port.matches("x".toCharArray(), "$argon2id$broken"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> port.matches("x".toCharArray(), "pbkdf2-sha256$210000$YWJj$ZGVm"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PBKDF2");
    }

    @Test
    @DisplayName("저장된 비용 파라미터가 상한을 넘으면 거부한다")
    void rejectsCostAboveMaximum() {
        PasswordHashPort strict = new Argon2idPasswordHashAdapter(
                new SecureRandom(),
                TEST_COST,
                8 * 1024,
                1,
                1);
        // m=16384 KiB > max 8192
        String oversized = "$argon2id$v=19$m=16384,t=1,p=1$AAAAAAAAAAAAAAAAAAAAAA$AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        assertThatThrownBy(() -> strict.matches("x".toCharArray(), oversized))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maximum");
    }
}
