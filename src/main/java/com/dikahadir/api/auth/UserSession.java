package com.dikahadir.api.auth;

import com.dikahadir.api.constants.Role;

/**
 * Immutable snapshot of an authenticated session.
 *
 * <p>The session cookie is issued by the server (iron encrypted, {@code HttpOnly} and
 * {@code Secure}) and therefore can never be reconstructed by the framework. It is
 * captured from the {@code Set-Cookie} header of {@code POST /api/login} and replayed
 * explicitly on every request.</p>
 */
public record UserSession(
        Role role,
        String email,
        String cookieName,
        String cookieValue,
        String userId,
        String fullname,
        String apiRole,
        String employeeType,
        boolean leader) {

    public String cookieHeader() {
        return cookieName + "=" + cookieValue;
    }

    public UserSession withProfile(String id, String name) {
        return new UserSession(role, email, cookieName, cookieValue, id, name,
                apiRole, employeeType, leader);
    }

    public boolean hasProfile() {
        return userId != null && !userId.isBlank();
    }
}
