# ML-DSA로 서명하고 검증하기

ML-DSA는 ECDSA와 같은 서명 역할을 맡는 양자내성 알고리즘입니다.
개인키로 메시지에 서명하고 공개키로 검증한다는 사용 흐름은 유지됩니다.
격자 문제를 기반으로 하는 다른 알고리즘과 키, 서명 형식을 사용하는 것이 차이입니다.

```mermaid
flowchart LR
    A[메시지] --> C[ML-DSA 서명]
    B[발급자의 비밀 개인키] --> C
    C --> D[메시지와 서명 전달]
    D --> E[ML-DSA 검증]
    F[발급자의 공개키] --> E
    E --> G[일치 또는 불일치]
```

## 현재 모듈로 실행하기

```java
import com.origemite.lib.pqc.signature.PqcSignaturePort;
import com.origemite.lib.pqc.signature.JdkMlDsaAdapter;
import com.origemite.lib.pqc.signature.MlDsaParameter;
import com.origemite.lib.pqc.support.PqcKeyPair;
import java.nio.charset.StandardCharsets;

PqcSignaturePort signatures = new JdkMlDsaAdapter();
MlDsaParameter parameter = MlDsaParameter.ML_DSA_65;
PqcKeyPair keys = signatures.generateKeyPair(parameter);
byte[] message = "member=42".getBytes(StandardCharsets.UTF_8);
byte[] signed = signatures.sign(keys.privateKey(), message, parameter);
System.out.println(signatures.verify(keys.publicKey(), message, signed, parameter)); // true
System.out.println(signatures.verify(keys.publicKey(), "member=99".getBytes(StandardCharsets.UTF_8), signed, parameter)); // false
```

ECDSA 예제와 역할은 같지만 ECDSA 키를 재사용하지 않습니다.

현재 선택지는 `ML_DSA_44`, `ML_DSA_65`, `ML_DSA_87`입니다.
예제의 65는 현재 모듈의 `recommended()` 반환값과 같으며 모든 서비스에 적용할 보편 권고로 쓰지 않습니다.

JWT 용도에서는 [파라미터별 서명 크기와 전환 기준](../hybrid/jwt-migration.md)을 함께 확인합니다.
현재 예제의 파라미터를 모든 토큰 서비스의 기본값으로 그대로 사용하지 않습니다.

## 기존 서명을 교체할 때

| 유지되는 개념 | 달라지는 부분 |
|---|---|
| 발급자는 개인키를 보관합니다. | ML-DSA 키를 새로 준비합니다. |
| 검증자는 공개키를 사용합니다. | 검증자도 ML-DSA를 지원해야 합니다. |
| 같은 메시지인지 확인합니다. | 알고리즘 식별자와 서명 크기, 저장과 전달 형식을 검토합니다. |

이 예제는 일반 메시지 서명이며 JWT 발급 예제가 아닙니다.
[JWT 전환 경계](../hybrid/jwt-migration.md)는 원리를 읽은 뒤 확인하면 됩니다.

[실제 구현](../../src/main/java/com/origemite/lib/pqc/signature/JdkMlDsaAdapter.java)

[NIST FIPS 204](https://csrc.nist.gov/pubs/fips/204/final)

[PQC 목록](index.md)
