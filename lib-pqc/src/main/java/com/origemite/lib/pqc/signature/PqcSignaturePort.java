package com.origemite.lib.pqc.signature;

import com.origemite.lib.pqc.support.PqcKeyPair;

/**
 * 양자내성 전자서명 계약. NIST ML-DSA(FIPS 204) 계열.
 * <p>
 * 비밀번호 해시의 솔트/페퍼와 무관하다. 메시지 무결성·출처 확인용이다.
 * SLH-DSA(FIPS 205)는 {@link PqcSlhDsaPort} / {@link BcSlhDsaAdapter}(BC)를 쓴다.
 */
public interface PqcSignaturePort {

    PqcKeyPair generateKeyPair(MlDsaParameter parameter);

    byte[] sign(byte[] privateKey, byte[] message, MlDsaParameter parameter);

    boolean verify(byte[] publicKey, byte[] message, byte[] signature, MlDsaParameter parameter);
}
