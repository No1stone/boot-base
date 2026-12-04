package com.origemite.lib.pqc.mac;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * HmacSHA256. JWT HS256의 원시 MAC에 해당한다.
 */
public class HmacSha256MacAdapter implements MacPort {

    private static final String JCA = "HmacSHA256";

    @Override
    public byte[] sign(byte[] key, byte[] message) {
        try {
            Mac mac = Mac.getInstance(JCA);
            mac.init(new SecretKeySpec(key, JCA));
            return mac.doFinal(message);
        } catch (Exception e) {
            throw new IllegalStateException("HMAC-SHA256 sign failed", e);
        }
    }

    @Override
    public boolean verify(byte[] key, byte[] message, byte[] expectedMac) {
        byte[] actual = sign(key, message);
        return constantTimeEquals(actual, expectedMac);
    }

    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) {
            return false;
        }
        int r = 0;
        for (int i = 0; i < a.length; i++) {
            r |= a[i] ^ b[i];
        }
        return r == 0;
    }
}
