package com.origemite.lib.pqc.kem;

/**
 * ML-KEM encapsulate 결과.
 * sharedSecret은 보통 KDF 입력으로 쓰고, encapsulation은 상대에게 전달한다.
 */
public record EncapsulationResult(byte[] sharedSecret, byte[] encapsulation) {

    public EncapsulationResult {
        sharedSecret = sharedSecret == null ? new byte[0] : sharedSecret.clone();
        encapsulation = encapsulation == null ? new byte[0] : encapsulation.clone();
    }

    @Override
    public byte[] sharedSecret() {
        return sharedSecret.clone();
    }

    @Override
    public byte[] encapsulation() {
        return encapsulation.clone();
    }
}
