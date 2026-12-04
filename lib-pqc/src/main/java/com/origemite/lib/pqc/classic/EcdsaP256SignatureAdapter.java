package com.origemite.lib.pqc.classic;

import com.origemite.lib.pqc.support.PqcKeyPair;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * ECDSA P-256 + SHA-256 ({@code SHA256withECDSA}). JWT ES256에 대응하는 원시 서명.
 */
public class EcdsaP256SignatureAdapter implements ClassicSignaturePort {

    private static final String KEY_ALG = "EC";
    private static final String CURVE = "secp256r1";
    private static final String SIGN_ALG = "SHA256withECDSA";

    @Override
    public PqcKeyPair generateKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(KEY_ALG);
            generator.initialize(new ECGenParameterSpec(CURVE));
            KeyPair keyPair = generator.generateKeyPair();
            return new PqcKeyPair(keyPair.getPublic().getEncoded(), keyPair.getPrivate().getEncoded());
        } catch (Exception e) {
            throw new IllegalStateException("ECDSA key generation failed", e);
        }
    }

    @Override
    public byte[] sign(byte[] privateKey, byte[] message) {
        try {
            PrivateKey key = KeyFactory.getInstance(KEY_ALG)
                    .generatePrivate(new PKCS8EncodedKeySpec(privateKey));
            Signature signature = Signature.getInstance(SIGN_ALG);
            signature.initSign(key);
            signature.update(message);
            return signature.sign();
        } catch (Exception e) {
            throw new IllegalStateException("ECDSA sign failed", e);
        }
    }

    @Override
    public boolean verify(byte[] publicKey, byte[] message, byte[] signatureBytes) {
        try {
            PublicKey key = KeyFactory.getInstance(KEY_ALG)
                    .generatePublic(new X509EncodedKeySpec(publicKey));
            Signature signature = Signature.getInstance(SIGN_ALG);
            signature.initVerify(key);
            signature.update(message);
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            throw new IllegalStateException("ECDSA verify failed", e);
        }
    }
}
