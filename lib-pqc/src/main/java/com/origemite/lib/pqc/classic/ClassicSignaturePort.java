package com.origemite.lib.pqc.classic;

import com.origemite.lib.pqc.support.PqcKeyPair;

/**
 * 기존(비-PQC) 공개키 서명 계약. ECDSA 등.
 * ML-DSA 전환 전 단계·비교 실험용.
 */
public interface ClassicSignaturePort {

    PqcKeyPair generateKeyPair();

    byte[] sign(byte[] privateKey, byte[] message);

    boolean verify(byte[] publicKey, byte[] message, byte[] signature);
}
