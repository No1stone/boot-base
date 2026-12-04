# SLH-DSA로 서명하고 검증하기

SLH-DSA도 개인키로 서명하고 공개키로 검증하는 양자내성 전자서명입니다.
ML-DSA가 격자 문제를 기반으로 하는 반면 SLH-DSA는 해시 기반 서명입니다.
다른 수학적 기반의 선택지를 비교할 때 살펴볼 수 있지만, 해시 기반이라는 이유만으로 모든 서비스에서 더 적합하다고 판단하지 않습니다.

```mermaid
flowchart LR
    A[원문 메시지] --> C[SLH-DSA로 서명 생성]
    B[비밀 개인키] --> C
    C --> D[메시지와 서명 전달]
    D --> E[공개키로 서명 검증]
    E --> F[일치 또는 불일치]
```

## 현재 모듈로 실행하기

```java
import com.origemite.lib.pqc.signature.PqcSlhDsaPort;
import com.origemite.lib.pqc.signature.BcSlhDsaAdapter;
import com.origemite.lib.pqc.signature.SlhDsaParameter;
import com.origemite.lib.pqc.support.PqcKeyPair;
import java.nio.charset.StandardCharsets;

PqcSlhDsaPort signatures = new BcSlhDsaAdapter();
SlhDsaParameter parameter = SlhDsaParameter.SLH_DSA_SHA2_128F;
PqcKeyPair keys = signatures.generateKeyPair(parameter);
byte[] message = "document=42".getBytes(StandardCharsets.UTF_8);
byte[] signed = signatures.sign(keys.privateKey(), message, parameter);
System.out.println(signatures.verify(keys.publicKey(), message, signed, parameter)); // true
System.out.println(signatures.verify(keys.publicKey(), "document=99".getBytes(StandardCharsets.UTF_8), signed, parameter)); // false
```

현재 Adapter는 Bouncy Castle의 `BC` Provider를 등록하거나 기존 등록을 사용합니다.
호출자가 예제 앞에서 Provider를 직접 등록할 필요는 없습니다.
`128`, `192`, `256`은 선택하는 보안 수준 계열이고, `F`와 `S`는 빠른 서명과 작은 서명 사이의 파라미터 선택입니다.
이 모듈은 SHA2 계열의 F와 S를 제공합니다.
최종 선택에는 서명 크기와 처리 시간, 요청당 검증 비용을 측정해야 합니다.

ML-DSA 서명이나 공개키를 여기에 그대로 넘겨 검증하지 않습니다.
현재 `sign`과 `verify`는 키 인코딩에 담긴 파라미터를 사용하며 전달한 enum과 키가 맞는지 별도로 검증하는 로직은 없습니다.
예제처럼 같은 파라미터로 키를 생성해 사용합니다.

[실제 구현](../../src/main/java/com/origemite/lib/pqc/signature/BcSlhDsaAdapter.java)

[NIST FIPS 205](https://csrc.nist.gov/pubs/fips/205/final)

[PQC 목록](index.md)
