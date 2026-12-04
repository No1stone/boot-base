# HMAC-SHA256으로 메시지가 바뀌었는지 확인하기

HMAC은 비밀키와 메시지로 인증 코드를 계산합니다.
받는 쪽도 같은 비밀키로 계산해 비교합니다.
메시지 내용을 숨기거나 원문을 복원하는 기능은 없습니다.

```mermaid
flowchart LR
    A[보낼 메시지] --> B[비밀키로 HMAC 계산]
    B --> C[메시지와 인증 코드 전달]
    C --> D[같은 비밀키로 다시 계산]
    D --> E[인증 코드 비교]
```

공유 비밀키를 가진 검증자는 같은 인증 코드도 만들 수 있습니다.
반면 공개키 서명에서는 검증자가 공개키만 받아 검증하고, 그 공개키로 새 서명을 만들 수는 없습니다.

```java
import com.origemite.lib.pqc.mac.MacPort;
import com.origemite.lib.pqc.mac.HmacSha256MacAdapter;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

MacPort mac = new HmacSha256MacAdapter();
byte[] key = new byte[32];
new SecureRandom().nextBytes(key);
byte[] message = "order=100".getBytes(StandardCharsets.UTF_8);
byte[] tag = mac.sign(key, message);
System.out.println(mac.verify(key, message, tag)); // true
System.out.println(mac.verify(key, "order=999".getBytes(StandardCharsets.UTF_8), tag)); // false
```

SHA-256만 계산하는 해시와 HMAC-SHA256은 다릅니다.
이 Adapter의 `sign`은 인터페이스 메서드 이름이며 공개키 전자서명이라는 뜻은 아닙니다.
API 요청에 사용하려면 이 코드 외에도 시간과 재전송 방지, 어떤 필드를 어떤 순서로 묶을지 정해야 합니다.
JWT HS256의 암호 연산은 HMAC-SHA256이지만 이 예제가 JWT를 생성하는 것은 아닙니다.

[실제 구현](../../src/main/java/com/origemite/lib/pqc/mac/HmacSha256MacAdapter.java)

[기존 방식 목록](index.md)
