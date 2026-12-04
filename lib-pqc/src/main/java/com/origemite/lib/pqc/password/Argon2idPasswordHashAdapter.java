package com.origemite.lib.pqc.password;

import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bouncy Castle {@link Argon2BytesGenerator} 기반 Argon2id 비밀번호 해시.
 * <p>
 * 저장 형식(PHC): {@code $argon2id$v=19$m=&lt;KiB&gt;,t=&lt;iter&gt;,p=&lt;lanes&gt;$&lt;saltB64&gt;$&lt;hashB64&gt;}
 * <p>
 * 페퍼: {@link PasswordHashPort}의 pepper 인자를 Argon2 <strong>secret</strong> 파라미터로 전달한다.
 * PBKDF2 Adapter처럼 비밀번호 char 배열에 페퍼를 이어 붙이지 않는다.
 * pepper가 null이거나 길이 0이면 secret 없이 계산한다.
 * <p>
 * PBKDF2 저장 문자열은 검증하지 않는다. 해당 형식은 {@link Pbkdf2PasswordHashAdapter}를 사용한다.
 */
public class Argon2idPasswordHashAdapter implements PasswordHashPort {

    private static final String ALGORITHM = "argon2id";
    private static final int VERSION = Argon2Parameters.ARGON2_VERSION_13; // 19
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;

    /**
     * 저장된 비용 파라미터 상한(검증 시 DoS 완화).
     * 생성 시 기본값보다 크게 쓸 수 있으나, 파싱된 값이 이 한도를 넘으면 거부한다.
     */
    public static final int MAX_MEMORY_KIB = 256 * 1024; // 256 MiB
    public static final int MAX_ITERATIONS = 10;
    public static final int MAX_PARALLELISM = 16;

    private static final Pattern ENCODED = Pattern.compile(
            "^\\$argon2id\\$v=(\\d+)\\$m=(\\d+),t=(\\d+),p=(\\d+)\\$([A-Za-z0-9+/]+)\\$([A-Za-z0-9+/]+)$");

    private final SecureRandom secureRandom;
    private final Argon2idCostParameters costParameters;
    private final int maxMemoryKib;
    private final int maxIterations;
    private final int maxParallelism;

    public Argon2idPasswordHashAdapter() {
        this(new SecureRandom(), Argon2idCostParameters.owaspMinimum());
    }

    public Argon2idPasswordHashAdapter(Argon2idCostParameters costParameters) {
        this(new SecureRandom(), costParameters);
    }

    public Argon2idPasswordHashAdapter(SecureRandom secureRandom, Argon2idCostParameters costParameters) {
        this(secureRandom, costParameters, MAX_MEMORY_KIB, MAX_ITERATIONS, MAX_PARALLELISM);
    }

    public Argon2idPasswordHashAdapter(
            SecureRandom secureRandom,
            Argon2idCostParameters costParameters,
            int maxMemoryKib,
            int maxIterations,
            int maxParallelism) {
        if (costParameters.memoryKib() > maxMemoryKib
                || costParameters.iterations() > maxIterations
                || costParameters.parallelism() > maxParallelism) {
            throw new IllegalArgumentException("cost parameters exceed configured maximums");
        }
        this.secureRandom = secureRandom;
        this.costParameters = costParameters;
        this.maxMemoryKib = maxMemoryKib;
        this.maxIterations = maxIterations;
        this.maxParallelism = maxParallelism;
    }

    @Override
    public String hash(char[] password) {
        return hash(password, null);
    }

    @Override
    public String hash(char[] password, byte[] pepper) {
        requirePassword(password);
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] derived = derive(password, salt, pepper, costParameters);
        try {
            return encode(costParameters, salt, derived);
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
        requirePassword(password);
        Parsed parsed = Parsed.parse(encodedHash, maxMemoryKib, maxIterations, maxParallelism);
        byte[] actual = derive(password, parsed.salt, pepper, parsed.cost);
        try {
            return constantTimeEquals(actual, parsed.hash);
        } finally {
            Arrays.fill(actual, (byte) 0);
        }
    }

    private byte[] derive(char[] password, byte[] salt, byte[] pepper, Argon2idCostParameters cost) {
        byte[] passwordBytes = charsToUtf8(password);
        try {
            Argon2Parameters.Builder builder = new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                    .withVersion(VERSION)
                    .withMemoryAsKB(cost.memoryKib())
                    .withIterations(cost.iterations())
                    .withParallelism(cost.parallelism())
                    .withSalt(salt);
            if (pepper != null && pepper.length > 0) {
                builder.withSecret(pepper);
            }
            Argon2BytesGenerator generator = new Argon2BytesGenerator();
            generator.init(builder.build());
            byte[] out = new byte[HASH_BYTES];
            generator.generateBytes(passwordBytes, out);
            return out;
        } finally {
            Arrays.fill(passwordBytes, (byte) 0);
        }
    }

    private static String encode(Argon2idCostParameters cost, byte[] salt, byte[] hash) {
        Base64.Encoder b64 = Base64.getEncoder().withoutPadding();
        return "$" + ALGORITHM
                + "$v=" + VERSION
                + "$m=" + cost.memoryKib()
                + ",t=" + cost.iterations()
                + ",p=" + cost.parallelism()
                + "$" + b64.encodeToString(salt)
                + "$" + b64.encodeToString(hash);
    }

    private static byte[] charsToUtf8(char[] password) {
        byte[] bytes = new String(password).getBytes(StandardCharsets.UTF_8);
        return bytes;
    }

    private static void requirePassword(char[] password) {
        if (password == null) {
            throw new IllegalArgumentException("password must not be null");
        }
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

    private record Parsed(Argon2idCostParameters cost, byte[] salt, byte[] hash) {
        static Parsed parse(String encoded, int maxMemoryKib, int maxIterations, int maxParallelism) {
            if (encoded == null || encoded.isBlank()) {
                throw new IllegalArgumentException("unsupported password hash format");
            }
            String normalized = encoded.trim();
            if (normalized.toLowerCase(Locale.ROOT).startsWith("pbkdf2-")) {
                throw new IllegalArgumentException("PBKDF2 hash must be verified with Pbkdf2PasswordHashAdapter");
            }
            Matcher matcher = ENCODED.matcher(normalized);
            if (!matcher.matches()) {
                throw new IllegalArgumentException("unsupported password hash format");
            }
            int version = Integer.parseInt(matcher.group(1));
            if (version != VERSION) {
                throw new IllegalArgumentException("unsupported argon2 version: " + version);
            }
            int memoryKib = Integer.parseInt(matcher.group(2));
            int iterations = Integer.parseInt(matcher.group(3));
            int parallelism = Integer.parseInt(matcher.group(4));
            if (memoryKib > maxMemoryKib || iterations > maxIterations || parallelism > maxParallelism) {
                throw new IllegalArgumentException("argon2 cost parameters exceed allowed maximum");
            }
            if (memoryKib <= 0 || iterations <= 0 || parallelism <= 0) {
                throw new IllegalArgumentException("argon2 cost parameters must be positive");
            }
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] salt = decoder.decode(matcher.group(5));
            byte[] hash = decoder.decode(matcher.group(6));
            if (salt.length == 0 || hash.length == 0) {
                throw new IllegalArgumentException("argon2 salt/hash must not be empty");
            }
            return new Parsed(new Argon2idCostParameters(memoryKib, iterations, parallelism), salt, hash);
        }
    }
}
