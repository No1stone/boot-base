package com.origemite.lib.pqc.kem;

import com.origemite.lib.pqc.support.PqcKeyPair;

import javax.crypto.KEM;
import javax.crypto.SecretKey;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * JDK SUN provider 기반 ML-KEM Adapter (JDK 24+).
 */
public class JdkMlKemAdapter implements PqcKemPort {

    private static final String KEM_FAMILY = "ML-KEM";

    @Override
    public PqcKeyPair generateKeyPair(MlKemParameter parameter) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(parameter.jcaName());
            KeyPair keyPair = generator.generateKeyPair();
            return new PqcKeyPair(keyPair.getPublic().getEncoded(), keyPair.getPrivate().getEncoded());
        } catch (Exception e) {
            throw new IllegalStateException("ML-KEM key generation failed: " + parameter.jcaName(), e);
        }
    }

    @Override
    public EncapsulationResult encapsulate(byte[] recipientPublicKey, MlKemParameter parameter) {
        try {
            PublicKey publicKey = restorePublicKey(recipientPublicKey, parameter);
            KEM kem = KEM.getInstance(KEM_FAMILY);
            KEM.Encapsulated encapsulated = kem.newEncapsulator(publicKey).encapsulate();
            SecretKey secret = encapsulated.key();
            return new EncapsulationResult(secret.getEncoded(), encapsulated.encapsulation());
        } catch (Exception e) {
            throw new IllegalStateException("ML-KEM encapsulate failed: " + parameter.jcaName(), e);
        }
    }

    @Override
    public byte[] decapsulate(byte[] recipientPrivateKey, byte[] encapsulation, MlKemParameter parameter) {
        try {
            PrivateKey privateKey = restorePrivateKey(recipientPrivateKey, parameter);
            KEM kem = KEM.getInstance(KEM_FAMILY);
            SecretKey secret = kem.newDecapsulator(privateKey).decapsulate(encapsulation);
            return secret.getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("ML-KEM decapsulate failed: " + parameter.jcaName(), e);
        }
    }

    private PublicKey restorePublicKey(byte[] encoded, MlKemParameter parameter) throws Exception {
        KeyFactory factory = KeyFactory.getInstance(parameter.jcaName());
        return factory.generatePublic(new X509EncodedKeySpec(encoded));
    }

    private PrivateKey restorePrivateKey(byte[] encoded, MlKemParameter parameter) throws Exception {
        KeyFactory factory = KeyFactory.getInstance(parameter.jcaName());
        return factory.generatePrivate(new PKCS8EncodedKeySpec(encoded));
    }
}
