package com.dikahadir.api.clients;

import com.dikahadir.api.auth.UserSession;
import com.dikahadir.api.constants.Role;
import io.restassured.response.Response;

import java.util.Map;

/**
 * Thin client that allows the security matrix to probe arbitrary endpoints with an
 * explicit identity (or anonymously) without duplicating request plumbing in tests.
 */
public class SecurityProbeClient extends BaseApiClient {

    public SecurityProbeClient(Role role) {
        super(role);
    }

    @Override
    public Response get(String path) {
        return super.get(path);
    }

    public Response getAs(UserSession session, String path) {
        return super.getAs(session, path, Map.of());
    }

    public Response postAnonymous(String path, Object body) {
        return super.postAnonymous(path, body);
    }

    @Override
    public Response patch(String path, Map<String, ?> pathParams, Object body) {
        return super.patch(path, pathParams, body);
    }
}
