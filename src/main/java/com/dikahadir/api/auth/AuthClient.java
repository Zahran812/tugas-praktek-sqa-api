package com.dikahadir.api.auth;

import com.dikahadir.api.config.ConfigManager;
import com.dikahadir.api.constants.Role;
import com.dikahadir.api.endpoints.AuthEndpoints;
import com.dikahadir.api.models.requests.LoginRequest;
import com.dikahadir.api.models.responses.LoginResponse;
import com.dikahadir.api.models.responses.UserProfileResponse;
import com.dikahadir.api.specifications.RequestSpecFactory;
import com.dikahadir.api.utils.JsonUtils;
import com.dikahadir.api.utils.SensitiveDataMasker;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Performs the login handshake used by HADIR and turns the issued cookie into a
 * reusable {@link UserSession}.
 *
 * <p>This class never caches: caching belongs to {@link SessionManager} so that tests
 * which must invalidate a session (logout) can always request a fresh one.</p>
 */
public final class AuthClient {

    private static final Logger LOG = LoggerFactory.getLogger(AuthClient.class);

    private AuthClient() {
    }

    public static UserSession login(Role role) {
        String email = ConfigManager.require(role.emailKey());
        String password = ConfigManager.require(role.passwordKey());

        Response response = loginRaw(email, RsaPasswordEncryptor.encrypt(password), "local");

        if (response.statusCode() != 200) {
            throw new AuthenticationException("Login failed for " + role.label()
                    + " (" + email + "): HTTP " + response.statusCode()
                    + " body=" + SensitiveDataMasker.maskBody(response.getBody().asString()));
        }

        String cookieName = ConfigManager.get("session.cookie.name");
        String cookieValue = extractCookieValue(response, cookieName);
        if (cookieValue == null || cookieValue.isBlank()) {
            throw new AuthenticationException("Login succeeded but cookie '" + cookieName
                    + "' was not present in the Set-Cookie header");
        }

        LoginResponse login = response.as(LoginResponse.class);

        UserSession session = new UserSession(
                role,
                email,
                cookieName,
                cookieValue,
                null,
                null,
                login.role(),
                login.employeeType(),
                login.isLeader());

        return enrichWithProfile(session);
    }

    /**
     * Raw login call used by the authentication scenarios (valid, invalid and malformed
     * credential combinations).
     */
    public static Response loginRaw(String email, String encPass, String strategy) {
        LoginRequest payload = LoginRequest.local(email, encPass);
        if (strategy != null) {
            payload = new LoginRequest(email, encPass, strategy);
        }
        return RequestSpecFactory.login()
                .body(JsonUtils.toJson(payload))
                .post(AuthEndpoints.LOGIN);
    }

    public static Response loginRawBody(String rawJsonBody) {
        return RequestSpecFactory.login()
                .body(rawJsonBody)
                .post(AuthEndpoints.LOGIN);
    }

    public static Response currentUser(UserSession session) {
        return RequestSpecFactory.authenticated(session)
                .get(AuthEndpoints.CURRENT_USER);
    }

    /**
     * Profile lookup without any session cookie, used by the unauthorized access scenarios.
     */
    public static Response currentUserAnonymous() {
        return RequestSpecFactory.anonymous()
                .get(AuthEndpoints.CURRENT_USER);
    }

    public static Response currentUserWithCookie(String cookieHeader) {
        return RequestSpecFactory.anonymous()
                .header("Cookie", cookieHeader)
                .get(AuthEndpoints.CURRENT_USER);
    }

    public static Response logout(UserSession session) {
        return RequestSpecFactory.authenticated(session)
                .post(AuthEndpoints.LOGOUT);
    }

    private static UserSession enrichWithProfile(UserSession session) {
        try {
            Response profileResponse = currentUser(session);
            if (profileResponse.statusCode() == 200) {
                UserProfileResponse profile = profileResponse.as(UserProfileResponse.class);
                return session.withProfile(profile.id(), profile.fullname());
            }
            LOG.warn("Session established but profile lookup returned HTTP {} - continuing without profile",
                    profileResponse.statusCode());
        } catch (RuntimeException e) {
            LOG.warn("Session established but profile lookup failed: {}", e.toString());
        }
        return session;
    }

    /**
     * Extracts a cookie value from the response. Manual parsing is used as a fallback
     * because the cookie attributes contain {@code Expires} values with commas.
     */
    static String extractCookieValue(Response response, String cookieName) {
        try {
            String parsed = response.getCookie(cookieName);
            if (parsed != null && !parsed.isBlank()) {
                return parsed;
            }
        } catch (RuntimeException ignored) {
            // fall through to manual header parsing
        }

        for (String header : response.getHeaders().getValues("Set-Cookie")) {
            for (String part : header.split(";")) {
                String trimmed = part.trim();
                if (trimmed.startsWith(cookieName + "=")) {
                    return trimmed.substring(cookieName.length() + 1);
                }
            }
        }
        return null;
    }
}
