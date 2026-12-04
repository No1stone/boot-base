# AES-GCM으로 개인정보를 암호화하고 복호화하기

AES는 같은 비밀키로 데이터를 암호화하고 복호화하는 대칭키 암호입니다.
GCM은 암호문이 바뀌었는지도 확인하는 동작 모드입니다.
이 모듈은 32바이트 키를 받는 AES-256-GCM을 구현합니다.

## 전화번호 한 건이 움직이는 과정

```mermaid
flowchart TD
    A[전화번호 원문] --> C[AES-GCM 암호화]
    B[비밀키 32바이트] --> C
    N[이번 암호화의 새 nonce] --> C
    C --> D[(nonce와 암호문과 인증 태그 저장)]
    D --> E[인증 태그 검사와 복호화]
    B --> E
    E --> F[전화번호 원문]
    F --> G[화면 마스킹은 별도 처리]
```

nonce는 같은 키로 같은 암호화 입력을 반복하지 않기 위한 값이며 비밀키는 아닙니다.
현재 Adapter는 암호화할 때 랜덤 12바이트 nonce를 만들고 출력 앞에 붙입니다.
복호화할 때는 그 앞부분을 다시 읽으므로 호출자가 nonce를 별도로 전달하지 않습니다.

## 현재 모듈로 실행하기

```java
import com.origemite.lib.pqc.symmetric.SymmetricEncryptionPort;
import com.origemite.lib.pqc.symmetric.AesGcmEncryptionAdapter;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

SymmetricEncryptionPort encryption = new AesGcmEncryptionAdapter();
byte[] key = new byte[32];
new SecureRandom().nextBytes(key); // 예제용 키이며 운영에서는 안전하게 보관합니다.
byte[] original = "010-1234-5678".getBytes(StandardCharsets.UTF_8);
byte[] stored = encryption.encrypt(key, original);
byte[] restored = encryption.decrypt(key, stored);
System.out.println(new String(restored, StandardCharsets.UTF_8)); // 010-1234-5678
```

32바이트는 256비트이며, 문자열 32글자와 같은 뜻은 아닙니다.
원문이 같아도 nonce가 달라지므로 암호문을 비교해서 검색하는 방식으로 사용하지 않습니다.
문자열 컬럼에 저장해야 하면 반환 바이트를 Base64로 표현할 수 있지만 Base64 자체가 암호화는 아닙니다.

## Vault 연동과 이 구현의 차이

| 호출 | 실제 암호화를 수행하는 곳 | 앱이 받는 키 |
|---|---|---|
| 현재 `SymmetricEncryptionPort.encrypt(key, data)` | 이 자바 프로세스 | 실제 AES 키 바이트 |
| 기존 `EncryptionPort.encrypt(keyName, text)`와 Vault Adapter | Vault Transit | 키 이름을 전달하며 이 호출에 실제 AES 키는 필요하지 않습니다. |

Vault가 AES를 쓰는지는 서버에 등록된 Transit 키 종류를 확인해야 합니다.
현재 모듈은 Vault의 암호문 형식이나 `EncUtils`의 AES-CBC 형식을 읽지 않습니다.
서로 다른 암호문을 그대로 넘기는 것은 마이그레이션이 아닙니다.

현재 출력은 `nonce 12바이트 | 암호문 | 인증 태그 16바이트`이며 키 버전과 알고리즘 식별자는 포함하지 않습니다.
[하이브리드](../hybrid/ml-kem-aes-gcm.md)는 이 Port를 주입받아 쓰고, `SealedPayload`용으로 nonce와 암호문 분리를 하이브리드 Adapter에서만 수행합니다.
운영 저장 형식에서는 어떤 키로 복호화할지 별도 메타데이터를 설계해야 합니다.
같은 키에서 nonce가 중복되지 않도록 키 사용량과 회전 정책도 관리합니다.
복호화 실패를 정상 빈 문자열로 바꾸지 않습니다.

[실제 구현](../../src/main/java/com/origemite/lib/pqc/symmetric/AesGcmEncryptionAdapter.java)

[NIST GCM 표준](https://csrc.nist.gov/pubs/sp/800/38/d/final)

[기존 방식 목록](index.md)
