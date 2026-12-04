# ML-KEM과 AES-GCM으로 데이터를 보내고 열기

받는 서버의 공개키만 알고 있고 미리 공유한 AES 키가 없다고 가정합니다.
ML-KEM으로 두 서버가 같은 비밀값을 얻고, AES-GCM으로 실제 메시지를 암복호화합니다.
이 조합에서 ML-KEM은 키 설정을, AES는 본문 보호를 맡습니다.

## 책임 나누기

| 구성 | 책임 |
|---|---|
| `PqcKemPort` / `JdkMlKemAdapter` | ML-KEM encapsulate·decapsulate |
| `SymmetricEncryptionPort` / `AesGcmEncryptionAdapter` | AES-GCM 암·복호 (`nonce \|\| ciphertext+tag`) |
| `PqcHybridEncryptionPort` / `JdkMlKemAesGcmHybridAdapter` | Port 조합, 실행 순서, `SealedPayload` 형식 변환 |
| 호출부 | 조합·키·`MlKemParameter` 선택 |

하이브리드 Adapter는 `Cipher`를 직접 만들지 않습니다.

## 보내는 쪽과 받는 쪽

```mermaid
sequenceDiagram
    participant A as 보내는 서버
    participant B as 받는 서버
    B->>B: ML-KEM 키쌍 생성
    B->>A: 공개키 전달
    A->>A: PqcKemPort.encapsulate
    A->>A: SymmetricEncryptionPort.encrypt
    A->>A: wire blob을 SealedPayload로 분리
    A->>B: encapsulation + nonce + ciphertext
    B->>B: PqcKemPort.decapsulate
    B->>B: SealedPayload를 wire blob으로 합침
    B->>B: SymmetricEncryptionPort.decrypt
```

## 데이터 형식

| 계층 | 형식 |
|---|---|
| AES Adapter | `nonce(12) \|\| ciphertext+tag` 한 덩어리 |
| `SealedPayload` | `encapsulation`, `nonce`, `ciphertext` 필드 분리 |
| 변환 | 하이브리드 Adapter의 `toSealedPayload` / `toAesWireBlob`에서만 처리 |

`SealedPayload`의 seal/open 계약(필드 분리)은 유지합니다.

## 현재 모듈로 실행하기

```java
import com.origemite.lib.pqc.hybrid.PqcHybridEncryptionPort;
import com.origemite.lib.pqc.hybrid.JdkMlKemAesGcmHybridAdapter;
import com.origemite.lib.pqc.hybrid.SealedPayload;
import com.origemite.lib.pqc.kem.JdkMlKemAdapter;
import com.origemite.lib.pqc.kem.MlKemParameter;
import com.origemite.lib.pqc.support.PqcKeyPair;
import com.origemite.lib.pqc.symmetric.AesGcmEncryptionAdapter;
import java.nio.charset.StandardCharsets;

JdkMlKemAdapter kem = new JdkMlKemAdapter();
AesGcmEncryptionAdapter aes = new AesGcmEncryptionAdapter();
MlKemParameter parameter = MlKemParameter.ML_KEM_768;
PqcKeyPair receiver = kem.generateKeyPair(parameter);
PqcHybridEncryptionPort encryption = new JdkMlKemAesGcmHybridAdapter(kem, aes);
SealedPayload sent = encryption.seal(
        receiver.publicKey(),
        "private-message".getBytes(StandardCharsets.UTF_8),
        parameter);
byte[] restored = encryption.open(receiver.privateKey(), sent, parameter);
System.out.println(new String(restored, StandardCharsets.UTF_8)); // private-message
```

| 반환 필드 | 의미 |
|---|---|
| `encapsulation` | 개인키로 같은 비밀값을 복원할 전달값입니다. |
| `nonce` | 해당 AES-GCM 암호화에 사용한 12바이트 값입니다. |
| `ciphertext` | 암호화된 본문과 GCM 인증 태그입니다. |

## 미해결: shared secret과 KDF

현재 ML-KEM 출력은 32바이트이고, 하이브리드는 이를 AES-256 키로 **직접** 사용합니다.
별도 KDF, 프로토콜 문맥 결합과 AAD 처리는 구현하지 않습니다.
`PqcKemPort` 주석의 “KDF 후 대칭암호에 넘긴다” 안내와 구현이 다르며, 이번 구조 변경에서도 프로토콜을 바꾸지 않았습니다.

`SealedPayload`에는 파라미터, 키 식별자와 키 버전, 전송 형식이 들어 있지 않습니다.
송신자 인증 서명, 재전송 방지와 프로토콜 수준 검증도 이 왕복 예제 밖의 책임입니다.

[실제 구현](../../src/main/java/com/origemite/lib/pqc/hybrid/JdkMlKemAesGcmHybridAdapter.java)

[앞 단계인 ML-KEM](../pqc/ml-kem.md), [AES-GCM](../classical/aes-gcm.md)

[결합 방식 목록](index.md)
