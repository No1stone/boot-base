package com.origemite.lib.pqc.password;

/**
 * Argon2id 비용 파라미터.
 * <p>
 * 메모리 단위는 RFC 9106 / 관례와 같이 <strong>KiB</strong>이다 (1 MiB = 1024 KiB).
 * {@link #owaspMinimum()} 값은 OWASP Password Storage Cheat Sheet의 Argon2id 최소 구성 예
 * (19 MiB, t=2, p=1)를 출발점으로 둔 것이며, 운영 서버의 최종 권고치를 성능 검증 없이 확정한 값이 아니다.
 */
public final class Argon2idCostParameters {

    /** OWASP 최소 예: 19 MiB = 19 × 1024 KiB. */
    public static final int OWASP_MIN_MEMORY_KIB = 19 * 1024;
    public static final int OWASP_MIN_ITERATIONS = 2;
    public static final int OWASP_MIN_PARALLELISM = 1;

    private final int memoryKib;
    private final int iterations;
    private final int parallelism;

    public Argon2idCostParameters(int memoryKib, int iterations, int parallelism) {
        if (memoryKib <= 0) {
            throw new IllegalArgumentException("memoryKib must be positive");
        }
        if (iterations <= 0) {
            throw new IllegalArgumentException("iterations must be positive");
        }
        if (parallelism <= 0) {
            throw new IllegalArgumentException("parallelism must be positive");
        }
        this.memoryKib = memoryKib;
        this.iterations = iterations;
        this.parallelism = parallelism;
    }

    /** OWASP 문서의 Argon2id 최소 구성 예 (측정 출발점). */
    public static Argon2idCostParameters owaspMinimum() {
        return new Argon2idCostParameters(OWASP_MIN_MEMORY_KIB, OWASP_MIN_ITERATIONS, OWASP_MIN_PARALLELISM);
    }

    public int memoryKib() {
        return memoryKib;
    }

    public int iterations() {
        return iterations;
    }

    public int parallelism() {
        return parallelism;
    }
}
