package com.origemite.lib.pqc.hybrid;

/**
 * ML-KEM으로 키를 합의하고 AES-GCM으로 보호한 페이로드.
 * nonce는 GCM용 12바이트. 솔트가 아니다.
 */
public record SealedPayload(byte[] encapsulation, byte[] nonce, byte[] ciphertext) {

    public SealedPayload {
        encapsulation = encapsulation == null ? new byte[0] : encapsulation.clone();
        nonce = nonce == null ? new byte[0] : nonce.clone();
        ciphertext = ciphertext == null ? new byte[0] : ciphertext.clone();
    }

    @Override
    public byte[] encapsulation() {
        return encapsulation.clone();
    }

    @Override
    public byte[] nonce() {
        return nonce.clone();
    }

    @Override
    public byte[] ciphertext() {
        return ciphertext.clone();
    }
}
