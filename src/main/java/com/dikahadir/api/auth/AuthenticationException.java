package com.dikahadir.api.auth;

/**
 * Raised when a session cannot be established, for example because the environment is
 * unavailable or the configured credentials are rejected.
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
