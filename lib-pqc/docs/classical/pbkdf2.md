# PBKDF2로 비밀번호를 저장하고 비교하기

로그인 비밀번호는 나중에 읽어 보여줄 정보가 아닙니다.
등록한 비밀번호와 지금 입력한 비밀번호가 같은지 확인하면 됩니다.
PBKDF2는 비밀번호와 솔트, 반복 횟수로 검증용 값을 계산합니다.

새 비밀번호 저장의 선택 기준은 [Argon2id](argon2id.md)에서 먼저 확인합니다.
현재 이 모듈에 PBKDF2가 있다는 것이 모든 신규 인증의 기본 선택이라는 뜻은 아닙니다.
Argon2id 저장 문자열을 이 Adapter에 넣으면 지원하지 않는 형식으로 예외가 납니다.

## 가입할 때와 로그인할 때

```mermaid
flowchart TD
    A[가입 비밀번호] --> B[새 솔트 생성 후 PBKDF2 계산]
    B --> C[(반복 횟수와 솔트와 검증값 저장)]
    D[로그인 비밀번호] --> E[저장된 반복 횟수와 솔트 읽기]
    C --> E
    E --> F[PBKDF2 다시 계산]
    F --> G[저장된 검증값과 비교]
    G --> H[일치 또는 불일치]
```

솔트는 검증 때 새로 뽑지 않고 저장된 값을 사용합니다.
다른 사용자나 비밀번호 재설정 때는 새로운 랜덤 솔트를 만듭니다.
선택적인 페퍼를 사용하면 검증 때도 같은 서버 비밀이 필요합니다.

## 현재 모듈로 실행하기

```java
import com.origemite.lib.pqc.password.PasswordHashPort;
import com.origemite.lib.pqc.password.Pbkdf2PasswordHashAdapter;

PasswordHashPort passwords = new Pbkdf2PasswordHashAdapter();
String stored = passwords.hash("sample-password".toCharArray());
boolean correct = passwords.matches("sample-password".toCharArray(), stored);
boolean incorrect = passwords.matches("different-password".toCharArray(), stored);
System.out.println(correct);   // true
System.out.println(incorrect); // false
```

실제 서비스에서는 요청에서 받은 비밀번호를 넘기고 반환된 문자열을 저장합니다.
예제의 비밀번호는 실행 설명용이며 저장값이나 입력 비밀번호를 로그에 남기지 않습니다.
`matches`에 지원하지 않는 저장 형식을 넣으면 현재 구현은 예외를 던집니다.
예전 SHA 저장값을 이 메서드에 넘긴다고 자동으로 이전되지 않습니다.

## 현재 저장 형식과 설정

| 항목 | 현재 구현 |
|---|---|
| 알고리즘 | `PBKDF2WithHmacSHA256` |
| 기본 반복 횟수 | 210,000회 |
| 솔트 | 매 해시 생성마다 랜덤 16바이트 |
| 결과 길이 | 256비트 |
| 저장 형식 | `pbkdf2-sha256$iterations$saltB64$hashB64` |
| 페퍼 | 두 번째 인자로 전달할 수 있으며 저장 문자열에는 포함하지 않습니다. |

210,000회는 현재 코드의 기본값이지 이 문서가 정한 운영 권고치가 아닙니다.
OWASP의 PBKDF2-HMAC-SHA256 지침과 서버 측 지연 예산을 확인해 별도로 선택합니다.
현재 OWASP 문서는 600,000회 이상을 안내하므로 현 기본값을 그대로 보안 기준 충족으로 설명하지 않습니다.
이 문서 작업에서는 구현 기본값을 변경하지 않았습니다.

[실제 구현](../../src/main/java/com/origemite/lib/pqc/password/Pbkdf2PasswordHashAdapter.java)

[OWASP 비밀번호 저장 지침](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html#pbkdf2)

[기존 방식 목록](index.md)
