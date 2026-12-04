# 내가 쓰던 암호 처리부터 이해하기

사용자 비밀번호를 확인하는 것, 개인정보를 검색하는 것, 조회한 정보를 가려서 보여주는 것, JWT를 검증하는 것은 서로 다른 작업입니다.
먼저 익숙한 서비스 흐름을 나눈 뒤, 각 단계가 어떤 알고리즘과 연결되는지 살펴봅니다.

실제 화면과 키 회전 흐름부터 보려면 [기존 사용 흐름과 캡처](classical/service-usage.md)를 먼저 읽습니다.
알고리즘을 선택하기 전 [애플리케이션 역할](classical/key-ownership-and-architecture.md)과 [비용 및 테스트 기준](classical/selection-and-cost.md)을 함께 확인합니다.

## 기존 서비스의 세 가지 흐름

### 비밀번호는 복호화하지 않고 비교합니다

가입 때 사용자별 솔트를 사용해 검증값을 저장하고, 로그인 때 저장된 솔트와 같은 방식으로 다시 계산해 비교합니다.
솔트는 사용자마다 다른 결과를 만들기 위한 값이며 비밀키가 아닙니다.
솔트에 더해 추측 비용을 높이는 비밀번호 전용 처리가 필요합니다.
현재 모듈은 그 역할을 PBKDF2로 제공합니다.

```mermaid
flowchart LR
    A[가입한 사용자의 비밀번호] --> C[비밀번호 검증값 계산]
    B[새 랜덤 솔트] --> C
    C --> D[(솔트와 검증값 저장)]
    E[로그인 때 입력한 비밀번호] --> F[저장된 솔트로 다시 계산]
    D --> F
    F --> G[저장된 검증값과 비교]
```

### 개인정보는 검색용 값과 복원용 값을 구분합니다

기존에 사용하던 흐름은 SHA 기반 값으로 검색하고, 별도 암호문을 복호화한 뒤 화면에서 일부 글자를 가리는 방식입니다.
검색은 같은 입력을 같은 조건으로 계산해 비교하는 과정이고, 마스킹은 복호화된 문자열을 표시하는 과정입니다.
아래는 이 사용 흐름을 설명하는 개념도이며, 현재 모든 단계가 자동으로 연결되어 있다는 뜻은 아닙니다.

```mermaid
flowchart TD
    A[전화번호 입력] --> B[표기 형식 정규화]
    B --> C[검색용 값 계산]
    C --> D[(검색 컬럼)]
    B --> E[키를 사용해 암호화]
    E --> F[(암호문 컬럼)]
    Q[조회 조건의 전화번호] --> R[같은 규칙으로 검색값 계산]
    R --> D
    D --> S[해당 행의 암호문 조회]
    F --> S
    S --> T[복호화 권한과 키로 원문 복원]
    T --> U[일부 글자를 가려 표시]
```

전화번호처럼 후보가 적은 값은 단순 SHA만으로 숨겼다고 보기 어렵습니다.
검색용 값의 생성 방식과 비밀키 사용 여부, 접근 통제를 함께 설계해야 합니다.
비밀번호 솔트를 임의로 재사용하거나 검색할 때마다 랜덤 솔트를 생성하는 방식으로 두 용도를 섞지 않습니다.
자세한 차이는 [SHA와 개인정보 검색](classical/sha-and-search.md)에서 설명합니다.

### JWT는 내용을 복호화하는 대신 서명을 확인합니다

서명된 JWT는 발급자가 만든 내용을 검증자가 바꾸지 않고 받았는지 확인합니다.
일반적인 서명 JWT의 내용은 암호화로 숨겨져 있지 않습니다.

```mermaid
flowchart LR
    A[발급 서버의 개인키] --> C[토큰 내용에 서명]
    B[토큰 내용] --> C
    C --> D[내용과 서명 전달]
    D --> E[게이트웨이가 공개키로 검증]
    F[발급 서버의 공개키] --> E
    E --> G[서명 검증 뒤 만료와 권한 확인]
```

[ECDSA](classical/ecdsa.md)를 이해한 뒤 [ML-DSA](pqc/ml-dsa.md)를 읽으면 같은 역할에서 무엇이 달라지는지 비교할 수 있습니다.
JWT 형식과 라이브러리 호환성은 마지막 [JWT 전환 경계](hybrid/jwt-migration.md)에서 다룹니다.

## 실제 저장소에서 확인한 경로

사용 경험과 현재 체크아웃의 코드를 구분합니다.
외부 서비스의 키 종류와 실제 배포 상태는 아래 코드만으로 확정할 수 없습니다.

| 위치 | 확인한 내용 |
|---|---|
| [`EncryptionPort`](../../lib-common/src/main/java/com/origemite/lib/common/encryption/EncryptionPort.java) | 키 이름을 받아 문자열을 암복호화하는 계약입니다. |
| [`VaultEncryptionAdapter`](../../api-auth/src/main/java/com/origemite/apiauth/support/encryption/VaultEncryptionAdapter.java) | Vault Transit에 암복호화를 위임합니다. 알고리즘은 해당 Vault 키 설정을 확인해야 합니다. |
| [`EncUtils`](../../lib-common/src/main/java/com/origemite/lib/common/util/EncUtils.java) | SHA-256과 SHA-512, AES-CBC 유틸이 있습니다. KMS 관련 코드는 주석 상태입니다. |
| [`MaskingUtils`](../../lib-common/src/main/java/com/origemite/lib/common/util/MaskingUtils.java) | 전화번호 등 복원된 문자열을 가리는 기능입니다. |
| [`BaseEntityListener`](../../lib-common/src/main/java/com/origemite/lib/common/base/BaseEntityListener.java) | 검색 해시와 KMS 처리 흔적이 주석으로 남아 있습니다. 현재 동작으로 간주하지 않습니다. |
| [`VaultJwtTokenProvider`](../../api-auth/src/main/java/com/origemite/apiauth/support/security/provider/VaultJwtTokenProvider.java) | 현재 헤더에 RS256을 지정하고 RSA 공개키를 읽습니다. ECDSA라고 일괄 표기하지 않습니다. |
| [`VaultTokenAdapter`](../../api-auth/src/main/java/com/origemite/apiauth/support/token/VaultTokenAdapter.java) | Vault Transit 서명을 호출합니다. |
| [`gateway` 토큰 Provider](../../gateway/src/main/java/com/origemite/gateway/filter/JwtTokenAuthenticationProvider.java) | HS256 생성 경로도 있어 발급과 검증을 경로별로 확인해야 합니다. |

## 이제 무엇을 읽을까

| 질문 | 읽을 문서 |
|---|---|
| 해시와 암호화, 서명이 어떻게 다른가 | [기존 방식](classical/index.md) |
| PQC로 바꾸는 부분은 어디인가 | [PQC](pqc/index.md) |
| 서로 다른 알고리즘은 어떻게 함께 쓰는가 | [하이브리드](hybrid/index.md) |

[모듈 입구로 돌아가기](../README.md)
