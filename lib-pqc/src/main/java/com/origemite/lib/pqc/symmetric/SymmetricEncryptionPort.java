package com.origemite.lib.pqc.symmetric;

/**
 * 대칭키 암·복호화 계약. 기본 구현은 AES-GCM.
 * nonce는 매 암호문마다 새로 만들며, 비밀번호 솔트와 다르다.
 */
public interface SymmetricEncryptionPort {

    byte[] encrypt(byte[] key, byte[] plaintext);

    byte[] decrypt(byte[] key, byte[] ciphertextBlob);
}
