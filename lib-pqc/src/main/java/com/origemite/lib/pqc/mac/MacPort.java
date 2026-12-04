package com.origemite.lib.pqc.mac;

/**
 * 메시지 인증 코드(MAC) 계약. JWT HS256과 같은 대칭 무결성 검증에 사용.
 */
public interface MacPort {

    byte[] sign(byte[] key, byte[] message);

    boolean verify(byte[] key, byte[] message, byte[] mac);
}
