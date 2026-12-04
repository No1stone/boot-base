package com.origemite.lib.pqc.support;

/**
 * JCA 인코딩된 키쌍.
 * publicKey: X.509 SubjectPublicKeyInfo, privateKey: PKCS#8.
 */
public record PqcKeyPair(byte[] publicKey, byte[] privateKey) {

    public PqcKeyPair {
        publicKey = publicKey == null ? new byte[0] : publicKey.clone();
        privateKey = privateKey == null ? new byte[0] : privateKey.clone();
    }

    @Override
    public byte[] publicKey() {
        return publicKey.clone();
    }

    @Override
    public byte[] privateKey() {
        return privateKey.clone();
    }
}
