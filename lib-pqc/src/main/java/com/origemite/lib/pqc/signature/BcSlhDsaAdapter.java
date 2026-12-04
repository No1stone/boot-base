package com.origemite.lib.pqc.signature;

import com.origemite.lib.pqc.support.PqcKeyPair;
import org.bouncycastle.jcajce.spec.SLHDSAParameterSpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Provider;
import java.security.PublicKey;
import java.security.Security;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * Bouncy Castle 기반 SLH-DSA Adapter (FIPS 205).
 */
public class BcSlhDsaAdapter implements PqcSlhDsaPort {

    private static final String ALGORITHM = "SLH-DSA";
    private static final Provider BC = ensureProvider();

    private static Provider ensureProvider() {
        Provider existing = Security.getProvider(BouncyCastleProvider.PROVIDER_NAME);
        if (existing != null) {
            return existing;
        }
        BouncyCastleProvider provider = new BouncyCastleProvider();
        Security.addProvider(provider);
        return provider;
    }

    @Override
    public PqcKeyPair generateKeyPair(SlhDsaParameter parameter) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(ALGORITHM, BC);
            generator.initialize(SLHDSAParameterSpec.fromName(parameter.jcaName()));
            KeyPair keyPair = generator.generateKeyPair();
            return new PqcKeyPair(keyPair.getPublic().getEncoded(), keyPair.getPrivate().getEncoded());
        } catch (Exception e) {
            throw new IllegalStateException("SLH-DSA key generation failed: " + parameter.jcaName(), e);
        }
    }

    @Override
    public byte[] sign(byte[] privateKey, byte[] message, SlhDsaParameter parameter) {
        try {
            PrivateKey key = restorePrivateKey(privateKey);
            Signature signature = Signature.getInstance(ALGORITHM, BC);
            signature.initSign(key);
            signature.update(message);
            return signature.sign();
        } catch (Exception e) {
            throw new IllegalStateException("SLH-DSA sign failed: " + parameter.jcaName(), e);
        }
    }

    @Override
    public boolean verify(byte[] publicKey, byte[] message, byte[] signatureBytes, SlhDsaParameter parameter) {
        try {
            PublicKey key = restorePublicKey(publicKey);
            Signature signature = Signature.getInstance(ALGORITHM, BC);
            signature.initVerify(key);
            signature.update(message);
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            throw new IllegalStateException("SLH-DSA verify failed: " + parameter.jcaName(), e);
        }
    }

    private PublicKey restorePublicKey(byte[] encoded) throws Exception {
        KeyFactory factory = KeyFactory.getInstance(ALGORITHM, BC);
        return factory.generatePublic(new X509EncodedKeySpec(encoded));
    }

    private PrivateKey restorePrivateKey(byte[] encoded) throws Exception {
        KeyFactory factory = KeyFactory.getInstance(ALGORITHM, BC);
        return factory.generatePrivate(new PKCS8EncodedKeySpec(encoded));
    }
}
