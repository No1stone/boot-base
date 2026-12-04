# PQC에서 바뀌는 역할 이해하기

PQC는 양자컴퓨터 공격에도 견디도록 설계한 암호 기술을 뜻합니다.
스프링의 인증 방식이나 JWT라는 데이터 형식 전체를 대신하는 이름은 아닙니다.
일반 CPU에서 실행할 수 있으며 양자컴퓨터를 준비할 필요도 없습니다.

## 기존 기술과 대응해서 읽기

| 필요한 역할 | 기존 공개키 기술 | 이 모듈에서 비교할 기술 |
|---|---|---|
| 상대와 공유 비밀값 설정 | RSA 키 전달, ECDH 키 설정 | [ML-KEM](ml-kem.md) |
| 개인키로 서명하고 공개키로 검증 | RSA 서명, ECDSA | [ML-DSA](ml-dsa.md), [SLH-DSA](slh-dsa.md) |
| 실제 데이터 암복호화 | AES-GCM | AES를 유지하며 키 길이와 운용을 검토합니다. |
| 비밀번호 저장 | 비밀번호 전용 해시와 KDF | PQC 서명으로 교체하지 않습니다. |

ECDSA 사용자는 먼저 ML-DSA를 읽고, 데이터를 암호화하려는 사용자는 ML-KEM의 역할을 읽습니다.
SLH-DSA는 같은 서명 목적에 다른 수학적 기반을 사용하는 선택지로 비교합니다.
특정 알고리즘을 모든 API의 기본값으로 정하지 않습니다.

## 서비스 목적에 맞춘 선택

| 서비스 목적 | 먼저 비교할 후보 | 판단 기준 |
|---|---|---|
| Auth 서명과 Gateway 공개키 검증 | ML-DSA-44와 ML-DSA-65 | 요구 보안 범주, 검증 CPU, 서명 크기와 JWT 라이브러리 지원을 확인합니다. |
| 해시 기반 양자내성 서명이 필요한 경우 | SLH-DSA | 다른 기반의 필요성과 실제 생성 및 검증 비용, 전송 크기를 확인합니다. |
| 개인정보 저장과 복원 | AES-256-GCM | 기존 역할을 유지하며 키 관리와 버전, nonce를 확인합니다. |
| 개인정보 검색 | HMAC-SHA256 등 별도 설계 | 검색용 비밀키와 정규화, 동일값 노출, 키 회전과 인덱스 이전을 봅니다. |
| 비밀번호 저장 | Argon2id 검토 또는 조건에 맞는 PBKDF2 | PQC 공개키 알고리즘으로 바꾸는 문제가 아닙니다. 현재 Argon2id는 미구현입니다. |

ML-DSA가 일반 메시지 서명에 동작해도 운영 JWT 통합이 끝난 것은 아닙니다.
표준과 크기는 [JWT 전환 경계](../hybrid/jwt-migration.md), 비밀번호 선택은 [Argon2id](../classical/argon2id.md)에서 확인합니다.

## 현재 구현과 환경

ML-KEM과 ML-DSA Adapter는 JDK 표준 암호 API를 사용합니다.
이 저장소는 Java 25로 빌드하며, 해당 JDK 구현의 도입 배경은 [JDK 24 공식 변경 사항](https://docs.oracle.com/en/java/javase/24/migrate/significant-changes-jdk-24.html)에서 확인할 수 있습니다.
SLH-DSA Adapter는 Bouncy Castle을 사용합니다.

파라미터 이름 뒤 숫자는 비밀번호 솔트나 AES 키 길이가 아닙니다.
각 표준에서 정한 파라미터 세트를 선택하는 이름이며 성능과 크기, 보안 범주를 함께 비교해야 합니다.

[FIPS 203](https://csrc.nist.gov/pubs/fips/203/final), [FIPS 204](https://csrc.nist.gov/pubs/fips/204/final), [FIPS 205](https://csrc.nist.gov/pubs/fips/205/final)

[전체 읽기 안내](../index.md)
