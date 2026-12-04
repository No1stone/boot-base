# ML-KEM으로 같은 비밀값을 만들기

AES로 데이터를 주고받으려면 양쪽이 같은 비밀키를 알아야 합니다.
아직 비밀키를 공유하지 않은 상대에게 공개키만 받아 시작하려면, 공유 비밀값을 안전하게 설정하는 방법이 필요합니다.
ML-KEM은 이 역할의 키 캡슐화 알고리즘입니다.

## 보내는 값과 보내지 않는 값

받는 서버가 먼저 공개키와 개인키를 만듭니다.
보내는 서버는 상대 공개키로 두 값을 계산합니다.
하나는 자신이 보관할 공유 비밀값이고 다른 하나는 상대에게 전달할 캡슐화 바이트입니다.
받는 서버는 개인키와 그 캡슐화 바이트로 같은 비밀값을 복원합니다.

```mermaid
sequenceDiagram
    participant A as 보내는 서버
    participant B as 받는 서버
    B->>B: 공개키와 비밀 개인키 생성
    B->>A: 공개키 전달
    A->>A: 공개키로 공유 비밀값과 캡슐화 바이트 생성
    A->>B: 캡슐화 바이트만 전달
    B->>B: 개인키로 같은 공유 비밀값 복원
    Note over A,B: 공유 비밀값 자체는 전송하지 않음
```

| 코드 용어 | 의미 | 전송하는가 |
|---|---|---|
| `sharedSecret` | 양쪽이 얻는 같은 비밀값입니다. | 그대로 전송하지 않습니다. |
| `encapsulation` | 상대 개인키로 비밀값을 복원할 때 사용하는 공개 전달값입니다. | 전달합니다. |
| `encapsulate` | 공개키로 위 두 결과를 만드는 작업입니다. | 메서드 이름입니다. |
| `decapsulate` | 개인키와 전달값으로 비밀값을 복원합니다. | 메서드 이름입니다. |

## 현재 모듈로 실행하기

```java
import com.origemite.lib.pqc.kem.PqcKemPort;
import com.origemite.lib.pqc.kem.JdkMlKemAdapter;
import com.origemite.lib.pqc.kem.MlKemParameter;
import com.origemite.lib.pqc.kem.EncapsulationResult;
import com.origemite.lib.pqc.support.PqcKeyPair;
import java.util.Arrays;

PqcKemPort kem = new JdkMlKemAdapter();
MlKemParameter parameter = MlKemParameter.ML_KEM_768;
PqcKeyPair receiver = kem.generateKeyPair(parameter);
EncapsulationResult sender = kem.encapsulate(receiver.publicKey(), parameter);
byte[] receiverSecret = kem.decapsulate(receiver.privateKey(), sender.encapsulation(), parameter);
System.out.println(Arrays.equals(sender.sharedSecret(), receiverSecret)); // true
```

이 예제에는 개인정보나 메시지 본문이 입력되지 않습니다.

ML-KEM만으로 문자열 암복호화를 완료한 것이 아니라 같은 비밀값을 얻은 것입니다.
실제 데이터 암호화는 [ML-KEM과 AES-GCM 조합](../hybrid/ml-kem-aes-gcm.md)에서 이어집니다.
Port 주석은 shared secret을 KDF 뒤에 쓰라고 안내하지만, 현재 하이브리드는 32바이트를 AES 키로 직접 쓰며 KDF는 아직 없습니다.

현재 선택지는 `ML_KEM_512`, `ML_KEM_768`, `ML_KEM_1024`입니다.
예제는 768을 명시적으로 선택하며 제품 전체의 보안 정책을 뜻하지 않습니다.
ML-KEM만으로 송신자의 신원이나 상대 공개키의 진위를 인증하지는 않으므로 키 배포의 신뢰도 별도로 필요합니다.

[실제 구현](../../src/main/java/com/origemite/lib/pqc/kem/JdkMlKemAdapter.java)

[NIST FIPS 203](https://csrc.nist.gov/pubs/fips/203/final)

[PQC 목록](index.md)
