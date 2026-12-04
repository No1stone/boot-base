package com.origemite.lib.pqc.kem;

import com.origemite.lib.pqc.support.PqcKeyPair;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class JdkMlKemAdapterTest {

    private final PqcKemPort kemPort = new JdkMlKemAdapter();

    @Test
    @DisplayName("ML-KEM-768 encapsulate/decapsulate가 같은 공유 비밀을 만든다")
    void encapsulateAndDecapsulate_roundTrip() {
        MlKemParameter parameter = MlKemParameter.ML_KEM_768;
        PqcKeyPair keyPair = kemPort.generateKeyPair(parameter);

        EncapsulationResult encapsulated = kemPort.encapsulate(keyPair.publicKey(), parameter);
        byte[] restored = kemPort.decapsulate(keyPair.privateKey(), encapsulated.encapsulation(), parameter);

        assertThat(encapsulated.sharedSecret()).hasSize(32);
        assertThat(restored).isEqualTo(encapsulated.sharedSecret());
        assertThat(Arrays.equals(keyPair.publicKey(), keyPair.privateKey())).isFalse();
    }
}
