package com.dikahadir.api.auth;

import com.dikahadir.api.config.ConfigManager;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Reproduces the client side credential protection used by the HADIR web application:
 * the plain password is encrypted with the published RSA public key using
 * {@code RSA/ECB/OAEPWithSHA-1AndMGF1Padding} (compatible with JSEncrypt's
 * {@code encrypt(value, "RSA-OAEP")}) and the ciphertext is Base64 encoded.
 */
public final class RsaPasswordEncryptor {

    private static final String TRANSFORMATION = "RSA/ECB/OAEPWithSHA-1AndMGF1Padding";

    private static volatile PublicKey cachedKey;

    private RsaPasswordEncryptor() {
    }

    public static String encrypt(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password to encrypt must not be null");
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey());
            byte[] encrypted = cipher.doFinal(plainPassword.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unable to encrypt credential with " + TRANSFORMATION, e);
        }
    }

    private static PublicKey publicKey() throws GeneralSecurityException {
        PublicKey key = cachedKey;
        if (key == null) {
            synchronized (RsaPasswordEncryptor.class) {
                key = cachedKey;
                if (key == null) {
                    key = buildKey(ConfigManager.require("rsa.public.key"));
                    cachedKey = key;
                }
            }
        }
        return key;
    }

    private static PublicKey buildKey(String configuredKey) throws GeneralSecurityException {
        String normalized = configuredKey
                .replaceAll("-----BEGIN [A-Z ]+-----", "")
                .replaceAll("-----END [A-Z ]+-----", "")
                .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(normalized);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
    }
}
