package com.dikahadir.api.auth;

import com.dikahadir.api.constants.Role;

import java.util.EnumMap;
import java.util.Map;

/**
 * Reuses one authenticated session per role for the whole suite.
 *
 * <p>Re-authenticating for every test would multiply login traffic and make the suite
 * slower and noisier. Tests that must exercise logout request a dedicated session
 * through {@link AuthClient#login(Role)} directly.</p>
 */
public final class SessionManager {

    private static final Map<Role, UserSession> SESSIONS = new EnumMap<>(Role.class);

    private SessionManager() {
    }

    public static synchronized UserSession get(Role role) {
        UserSession existing = SESSIONS.get(role);
        if (existing != null) {
            return existing;
        }
        UserSession created = AuthClient.login(role);
        SESSIONS.put(role, created);
        return created;
    }

    /**
     * Drops the cached session locally. The server side session is left untouched, which
     * is what most tests want.
     */
    public static synchronized void invalidate(Role role) {
        SESSIONS.remove(role);
    }

    public static synchronized void invalidateAll() {
        SESSIONS.clear();
    }
}
