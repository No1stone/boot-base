package com.origemite.lib.pqc.kem;

/**
 * FIPS 203 ML-KEM 파라미터 세트. JDK {@code KeyPairGenerator}/{@code KEM} 이름과 동일.
 */
public enum MlKemParameter {
    ML_KEM_512("ML-KEM-512"),
    ML_KEM_768("ML-KEM-768"),
    ML_KEM_1024("ML-KEM-1024");

    private final String jcaName;

    MlKemParameter(String jcaName) {
        this.jcaName = jcaName;
    }

    public String jcaName() {
        return jcaName;
    }

    /** JDK 기본값과 동일하게 768을 권장 기본으로 둔다. */
    public static MlKemParameter recommended() {
        return ML_KEM_768;
    }
}
