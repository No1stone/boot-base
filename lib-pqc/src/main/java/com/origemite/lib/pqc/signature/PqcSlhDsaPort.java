package com.origemite.lib.pqc.signature;

import com.origemite.lib.pqc.support.PqcKeyPair;

/**
 * 양자내성 전자서명 계약. NIST SLH-DSA(FIPS 205) 계열.
 * <p>
 * JDK SUN에는 없어 Bouncy Castle(BC) Adapter로 제공한다.
 */
public interface PqcSlhDsaPort {

    PqcKeyPair generateKeyPair(SlhDsaParameter parameter);

    byte[] sign(byte[] privateKey, byte[] message, SlhDsaParameter parameter);

    boolean verify(byte[] publicKey, byte[] message, byte[] signature, SlhDsaParameter parameter);
}
