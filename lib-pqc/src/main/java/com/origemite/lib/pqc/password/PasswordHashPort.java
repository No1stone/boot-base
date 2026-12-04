package com.origemite.lib.pqc.password;

/**
 * 비밀번호 해시 계약. PQC가 아니라 인증용 KDF/해시.
 * <p>
 * 솔트는 필수(항목마다 랜덤). 페퍼는 선택(서버 공통 비밀)이며 있으면 해시 입력에 결합한다.
 */
public interface PasswordHashPort {

    /** 솔트를 새로 만들어 해시 문자열을 만든다. */
    String hash(char[] password);

    /** 서버 페퍼를 포함해 해시한다. pepper가 null/빈 값이면 솔트만 사용. */
    String hash(char[] password, byte[] pepper);

    boolean matches(char[] password, String encodedHash);

    boolean matches(char[] password, byte[] pepper, String encodedHash);
}
