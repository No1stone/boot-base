# ECDSA로 서명하고 공개키로 검증하기

ECDSA는 타원곡선 기반 전자서명입니다.
개인키를 가진 쪽이 메시지에 서명하고, 공개키를 가진 쪽은 메시지와 서명이 맞는지 확인합니다.
이 과정에서 메시지를 암호화하거나 복호화하지 않습니다.

## 발급 서버와 게이트웨이로 이해하기

```mermaid
flowchart LR
    subgraph issuer[발급 서버]
        M[메시지] --> S[서명 생성]
        K[비밀 개인키] --> S
    end
    S --> T[메시지와 서명 전달]
    subgraph verifier[게이트웨이]
        T --> V[서명 검증]
        P[발급자의 공개키] --> V
        V --> R[일치 또는 불일치]
    end
```

공개키로 서명을 검증한다고 메시지 내용이 숨겨지는 것은 아닙니다.
공개키 자체를 신뢰할 수 있는 경로에서 가져와야 발급자도 신뢰할 수 있습니다.

## 현재 모듈로 실행하기

```java
import com.origemite.lib.pqc.classic.ClassicSignaturePort;
import com.origemite.lib.pqc.classic.EcdsaP256SignatureAdapter;
import com.origemite.lib.pqc.support.PqcKeyPair;
import java.nio.charset.StandardCharsets;

ClassicSignaturePort signatures = new EcdsaP256SignatureAdapter();
PqcKeyPair keys = signatures.generateKeyPair();
byte[] message = "member=42".getBytes(StandardCharsets.UTF_8);
byte[] signed = signatures.sign(keys.privateKey(), message);
System.out.println(signatures.verify(keys.publicKey(), message, signed)); // true
System.out.println(signatures.verify(keys.publicKey(), "member=99".getBytes(StandardCharsets.UTF_8), signed)); // false
```

현재 구현은 P-256 곡선과 `SHA256withECDSA`를 사용합니다.
반환한 개인키는 PKCS#8, 공개키는 X.509 SubjectPublicKeyInfo 인코딩 바이트입니다.
`PqcKeyPair`라는 공통 반환 타입을 사용하지만 ECDSA가 PQC라는 뜻은 아닙니다.

## JWT로 연결하기 전에

위 예제의 메시지는 일반 바이트입니다.
실제 JWT는 정해진 헤더와 본문 표현을 서명해야 하며 JCA의 ECDSA 서명 형식과 JWT에서 요구하는 형식도 맞춰야 합니다.
현재 JCA `SHA256withECDSA` 출력은 ASN.1 DER 형식이므로 이를 그대로 Base64url로 붙이면 올바른 ES256 JWT가 되는 것은 아닙니다.
이 모듈은 그 JWT 변환을 구현하지 않습니다.

기존 서명 역할을 이해했다면 [ML-DSA](../pqc/ml-dsa.md)를 같은 그림으로 비교합니다.
운영 토큰의 실제 변경 범위는 [JWT 전환 경계](../hybrid/jwt-migration.md)에서 설명합니다.

[실제 구현](../../src/main/java/com/origemite/lib/pqc/classic/EcdsaP256SignatureAdapter.java)

[ES256의 ECDSA 서명 형식](https://www.rfc-editor.org/rfc/rfc7518#section-3.4)

[기존 방식 목록](index.md)
