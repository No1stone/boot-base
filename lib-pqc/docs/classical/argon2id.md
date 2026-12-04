# Argon2id로 비밀번호 저장하기

현재 `PasswordHashPort` 구현은 두 가지입니다.
- `Argon2idPasswordHashAdapter` — 신규 저장의 우선 검토 후보 (Bouncy Castle `Argon2BytesGenerator`)
- `Pbkdf2PasswordHashAdapter` — 기존 PBKDF2 저장값 호환

이 문서는 Argon2id 선택 이유와 비용, 저장 형식, 페퍼 계약을 설명합니다.
운영 회원 DB나 로그인 경로를 이 Adapter 추가만으로 자동 전환하지 않습니다.

## SHA와 무엇이 다른가

로그인 비밀번호는 복호화해서 읽을 값이 아니라 입력한 후보가 맞는지 비교할 값입니다.
SHA는 빠르게 계산하는 일반 해시이고, 사용자별 솔트를 붙여도 후보 하나를 계산하는 비용이 자동으로 커지지 않습니다.
Argon2id는 계산 시간뿐 아니라 메모리 사용량도 요구해 비밀번호 추측 비용을 높이는 방식입니다.
솔트는 여전히 검증값 생성마다 새로 필요합니다.

```mermaid
flowchart TD
    A[가입 또는 비밀번호 변경] --> B[새 랜덤 솔트와 비용 파라미터 선택]
    B --> C[Argon2id로 검증값 계산]
    C --> D[(알고리즘과 파라미터와 솔트와 검증값 저장)]
    E[로그인 비밀번호] --> F[저장된 형식과 파라미터로 계산]
    D --> F
    F --> G[검증값 비교]
    G --> H[성공 후 필요하면 새 정책으로 재해시]
```

## 어떤 상황에서 선택하는가

| 항목 | Argon2id | PBKDF2-HMAC-SHA256 |
|---|---|---|
| 목적 | 비밀번호 검증값을 저장합니다. | 같은 목적입니다. |
| 비용 조절 | 메모리(KiB), 반복 횟수(t), 병렬도(p) | 주로 반복 횟수 |
| 앱의 부담 | 동시 로그인에서 CPU와 **메모리** 예산 | 반복 연산 CPU와 지연 |
| 선택 방향 | 신규 비밀번호 저장의 우선 검토 후보 | 기존 데이터 호환·특정 검증 요구 |
| 현재 모듈 | `Argon2idPasswordHashAdapter` | `Pbkdf2PasswordHashAdapter` |

OWASP는 Argon2id의 최소 구성 예로 메모리 19MiB, 반복 2회, 병렬도 1을 제시합니다.
PBKDF2-HMAC-SHA256에 대해서는 600,000회 이상을 안내합니다.
이는 측정 출발점이며 운영 서버의 권장값을 성능 검증 없이 확정하는 근거로 쓰지 않습니다. [OWASP 공식 지침](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)

## 기본 비용 파라미터와 단위

| 항목 | 기본값 (`Argon2idCostParameters.owaspMinimum()`) | 단위·근거 |
|---|---|---|
| 메모리 `m` | 19 × 1024 = **19456** | **KiB** (19 MiB). OWASP 최소 구성 예 |
| 반복 `t` | **2** | OWASP 최소 구성 예 |
| 병렬도 `p` | **1** | OWASP 최소 구성 예 |
| 솔트 | 16바이트 랜덤 | 매 `hash` 호출 |
| 검증값 길이 | 32바이트 | Adapter 고정 |
| 검증 시 상한 | m ≤ 256 MiB, t ≤ 10, p ≤ 16 | 저장된 비정상 큰 값으로 자원을 소모하지 않기 위한 거부 한도 |

생성자에서 `Argon2idCostParameters`로 다른 비용을 넣을 수 있습니다.
상한을 넘는 생성 파라미터나, 저장 문자열에 상한을 넘는 비용이 있으면 `IllegalArgumentException`입니다.

## 페퍼 계약

`PasswordHashPort`의 `pepper` 인자를 지원합니다.

| Adapter | 페퍼 처리 |
|---|---|
| Argon2id | Argon2 **secret** 파라미터로 전달 (BC `withSecret`). 비밀번호 문자열에 이어 붙이지 않음 |
| PBKDF2 | 비밀번호 char 배열 뒤에 페퍼 바이트를 char로 이어 붙임 |

두 구현의 결합 방식이 다릅니다. Argon2id 저장값을 PBKDF2 페퍼 규칙으로 검증하거나 그 반대를 하지 않습니다.
pepper가 null이거나 길이 0이면 secret 없이 계산합니다.
라이브러리가 지원하지 않는 방식을 임의 문자열 결합으로 대체하지 않습니다.

## 저장 형식 (PHC)

```text
$argon2id$v=19$m=<KiB>,t=<iter>,p=<lanes>$<saltB64>$<hashB64>
```

salt·hash는 padding 없는 Base64입니다.
버전은 Argon2 v=19 (`ARGON2_VERSION_13`)만 허용합니다.

PBKDF2 형식(`pbkdf2-sha256$...`)을 이 Adapter의 `matches`에 넣으면 예외를 던집니다.
기존 PBKDF2 검증은 `Pbkdf2PasswordHashAdapter`를 그대로 사용합니다.

## 현재 모듈로 실행하기

```java
import com.origemite.lib.pqc.password.PasswordHashPort;
import com.origemite.lib.pqc.password.Argon2idPasswordHashAdapter;
import com.origemite.lib.pqc.password.Argon2idCostParameters;

PasswordHashPort passwords = new Argon2idPasswordHashAdapter(); // OWASP 최소 예 기본값
String stored = passwords.hash("sample-password".toCharArray());
boolean correct = passwords.matches("sample-password".toCharArray(), stored);
boolean incorrect = passwords.matches("different-password".toCharArray(), stored);
System.out.println(correct);   // true
System.out.println(incorrect); // false

// 비용을 명시할 때
PasswordHashPort custom = new Argon2idPasswordHashAdapter(
        Argon2idCostParameters.owaspMinimum());
```

## 기존 SHA와 PBKDF2 저장값

| 저장된 값 | 검증 | 전환 |
|---|---|---|
| 기존 SHA 계열 | 기존 경로 | 로그인 성공 시 원문으로 새 Argon2id 가능 |
| PBKDF2 형식 | `Pbkdf2PasswordHashAdapter` | 정책상 필요하면 성공 후 재해시 |
| Argon2id 형식 | `Argon2idPasswordHashAdapter` | 비용 정책 변경 시 재해시 검토 |

원래 비밀번호 없이 저장 해시를 복호화해 바꾸지 않습니다.
운영 회원 데이터 일괄 마이그레이션은 이 모듈 추가와 분리합니다.

## 테스트와 성능

단위 테스트는 정상·실패 검증, 랜덤 솔트, 형식 왕복, 손상 입력, 비용 상한을 확인합니다.
테스트에 쓰는 낮은 메모리 설정은 **정확성용**이며 운영 성능을 나타내지 않습니다.

이번 작업에서는 메모리·동시 로그인 부하를 **측정하지 않았습니다**.
측정하지 않은 p95·동시 검증 한도를 주장하지 않습니다.
부하를 볼 때는 [비용 및 테스트](selection-and-cost.md)의 기준과 실행 환경(CPU 제한, JDK, m/t/p, 동시성)을 함께 기록합니다.

[RFC 9106](https://www.rfc-editor.org/rfc/rfc9106), [실제 구현](../../src/main/java/com/origemite/lib/pqc/password/Argon2idPasswordHashAdapter.java), [PBKDF2](pbkdf2.md), [비용 및 테스트](selection-and-cost.md)
