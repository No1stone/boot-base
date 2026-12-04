package com.origemite.lib.pqc.signature;

/**
 * FIPS 205 SLH-DSA 파라미터 세트 (SHA2 계열).
 * <p>
 * JCA 이름은 Bouncy Castle 프로바이더 기준이다.
 */
public enum SlhDsaParameter {
    SLH_DSA_SHA2_128F("SLH-DSA-SHA2-128F"),
    SLH_DSA_SHA2_128S("SLH-DSA-SHA2-128S"),
    SLH_DSA_SHA2_192F("SLH-DSA-SHA2-192F"),
    SLH_DSA_SHA2_192S("SLH-DSA-SHA2-192S"),
    SLH_DSA_SHA2_256F("SLH-DSA-SHA2-256F"),
    SLH_DSA_SHA2_256S("SLH-DSA-SHA2-256S");

    private final String jcaName;

    SlhDsaParameter(String jcaName) {
        this.jcaName = jcaName;
    }

    public String jcaName() {
        return jcaName;
    }

    /** BC 기본(미초기화)과 같이 빠른 128F를 권장 기본으로 둔다. */
    public static SlhDsaParameter recommended() {
        return SLH_DSA_SHA2_128F;
    }
}
