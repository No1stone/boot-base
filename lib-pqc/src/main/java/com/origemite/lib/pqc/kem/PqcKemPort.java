package com.origemite.lib.pqc.kem;

import com.origemite.lib.pqc.support.PqcKeyPair;

/**
 * 양자내성 키 캡슐화(KEM) 계약. NIST ML-KEM(FIPS 203) 계열.
 * <p>
 * 솔트/페퍼는 쓰지 않는다. 키 생성·캡슐화 난수는 구현(JCA)이 처리한다.
 * 공유 비밀로 데이터를 직접 암호화하지 말고, KDF 후 대칭암호에 넘긴다.
 */
public interface PqcKemPort {

    PqcKeyPair generateKeyPair(MlKemParameter parameter);

    EncapsulationResult encapsulate(byte[] recipientPublicKey, MlKemParameter parameter);

    byte[] decapsulate(byte[] recipientPrivateKey, byte[] encapsulation, MlKemParameter parameter);
}
