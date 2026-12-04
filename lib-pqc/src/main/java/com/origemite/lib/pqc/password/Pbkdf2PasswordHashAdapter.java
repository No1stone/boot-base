package com.origemite.lib.pqc.password;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * PBKDF2-HMAC-SHA256 기반 비밀번호 해시.
 * 저장 형식: {@code pbkdf2-sha256$iterations$saltB64$hashB64}
 */
public class Pbkdf2PasswordHashAdapter implements PasswordHashPort {

    private static final String PREFIX = "pbkdf2-sha256";
    private static final String JCA = "PBKDF2WithHmacSHA256";
    private static final int DEFAULT_ITERATIONS = 210_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private final SecureRandom secureRandom;
    private final int iterations;

    public Pbkdf2PasswordHashAdapter() {
        this(new SecureRandom(), DEFAULT_ITERATIONS);
    }

    public Pbkdf2PasswordHashAdapter(SecureRandom secureRandom, int iterations) {
        this.secureRandom = secureRandom;
        this.iterations = iterations;
    }

    @Override
    public String hash(char[] password) {
        return hash(password, null);
    }

    @Override
    public String hash(char[] password, byte[] pepper) {
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] derived = derive(password, salt, pepper, iterations);
        try {
            return PREFIX + "$" + iterations + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(derived);
        } finally {
            Arrays.fill(derived, (byte) 0);
        }
    }

    @Override
    public boolean matches(char[] password, String encodedHash) {
        return matches(password, null, encodedHash);
    }

    @Override
    public boolean matches(char[] password, byte[] pepper, String encodedHash) {
        Parsed parsed = Parsed.parse(encodedHash);
        byte[] actual = derive(password, parsed.salt, pepper, parsed.iterations);
        try {
            return constantTimeEquals(actual, parsed.hash);
        } finally {
            Arrays.fill(actual, (byte) 0);
        }
    }

    private byte[] derive(char[] password, byte[] salt, byte[] pepper, int iter) {
        char[] material = password;
        char[] combined = null;
        if (pepper != null && pepper.length > 0) {
            combined = concatPasswordAndPepper(password, pepper);
            material = combined;
        }
        try {
            PBEKeySpec spec = new PBEKeySpec(material, salt, iter, KEY_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(JCA);
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("password hash failed", e);
        } finally {
            if (combined != null) {
                Arrays.fill(combined, '\0');
            }
        }
    }

    private static char[] concatPasswordAndPepper(char[] password, byte[] pepper) {
        char[] pepperChars = new char[pepper.length];
        for (int i = 0; i < pepper.length; i++) {
            pepperChars[i] = (char) (pepper[i] & 0xff);
        }
        char[] out = Arrays.copyOf(password, password.length + pepperChars.length);
        System.arraycopy(pepperChars, 0, out, password.length, pepperChars.length);
        Arrays.fill(pepperChars, '\0');
        return out;
    }

    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) {
            return false;
        }
        int r = 0;
        for (int i = 0; i < a.length; i++) {
            r |= a[i] ^ b[i];
        }
        return r == 0;
    }

    private record Parsed(int iterations, byte[] salt, byte[] hash) {
        static Parsed parse(String encoded) {
            String[] parts = encoded.split("\\$");
            if (parts.length != 4 || !PREFIX.equals(parts[0])) {
                throw new IllegalArgumentException("unsupported password hash format");
            }
            return new Parsed(
                    Integer.parseInt(parts[1]),
                    Base64.getDecoder().decode(parts[2]),
                    Base64.getDecoder().decode(parts[3]));
        }
    }
}
