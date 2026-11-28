package com.dikahadir.api.models.requests;

/**
 * Login payload. The password is sent as {@code encPass} (RSA-OAEP + Base64), never plain.
 */
public record LoginRequest(String email, String encPass, String strategy) {

    public static LoginRequest local(String email, String encryptedPassword) {
        return new LoginRequest(email, encryptedPassword, "local");
    }
}
