package com.origemite.lib.pqc.signature;

/**
 * FIPS 204 ML-DSA 파라미터 세트.
 */
public enum MlDsaParameter {
    ML_DSA_44("ML-DSA-44"),
    ML_DSA_65("ML-DSA-65"),
    ML_DSA_87("ML-DSA-87");

    private final String jcaName;

    MlDsaParameter(String jcaName) {
        this.jcaName = jcaName;
    }

    public String jcaName() {
        return jcaName;
    }

    /** JDK 기본값과 동일하게 65를 권장 기본으로 둔다. */
    public static MlDsaParameter recommended() {
        return ML_DSA_65;
    }
}
