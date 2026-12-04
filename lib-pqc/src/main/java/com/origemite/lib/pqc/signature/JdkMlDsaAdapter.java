package com.origemite.lib.pqc.signature;

import com.origemite.lib.pqc.support.PqcKeyPair;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * JDK SUN provider 기반 ML-DSA Adapter (JDK 24+).
 */
public class JdkMlDsaAdapter implements PqcSignaturePort {

    private static final String SIGNATURE_FAMILY = "ML-DSA";

    @Override
    public PqcKeyPair generateKeyPair(MlDsaParameter parameter) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(parameter.jcaName());
            KeyPair keyPair = generator.generateKeyPair();
            return new PqcKeyPair(keyPair.getPublic().getEncoded(), keyPair.getPrivate().getEncoded());
        } catch (Exception e) {
            throw new IllegalStateException("ML-DSA key generation failed: " + parameter.jcaName(), e);
        }
    }

    @Override
    public byte[] sign(byte[] privateKey, byte[] message, MlDsaParameter parameter) {
        try {
            PrivateKey key = restorePrivateKey(privateKey, parameter);
            Signature signature = Signature.getInstance(SIGNATURE_FAMILY);
            signature.initSign(key);
            signature.update(message);
            return signature.sign();
        } catch (Exception e) {
            throw new IllegalStateException("ML-DSA sign failed: " + parameter.jcaName(), e);
        }
    }

    @Override
    public boolean verify(byte[] publicKey, byte[] message, byte[] signatureBytes, MlDsaParameter parameter) {
        try {
            PublicKey key = restorePublicKey(publicKey, parameter);
            Signature signature = Signature.getInstance(SIGNATURE_FAMILY);
            signature.initVerify(key);
            signature.update(message);
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            throw new IllegalStateException("ML-DSA verify failed: " + parameter.jcaName(), e);
        }
    }

    private PublicKey restorePublicKey(byte[] encoded, MlDsaParameter parameter) throws Exception {
        KeyFactory factory = KeyFactory.getInstance(parameter.jcaName());
        return factory.generatePublic(new X509EncodedKeySpec(encoded));
    }

    private PrivateKey restorePrivateKey(byte[] encoded, MlDsaParameter parameter) throws Exception {
        KeyFactory factory = KeyFactory.getInstance(parameter.jcaName());
        return factory.generatePrivate(new PKCS8EncodedKeySpec(encoded));
    }
}
