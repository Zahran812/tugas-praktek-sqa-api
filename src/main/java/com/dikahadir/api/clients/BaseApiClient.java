package com.dikahadir.api.clients;

import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.auth.UserSession;
import com.dikahadir.api.config.ConfigManager;
import com.dikahadir.api.constants.Role;
import com.dikahadir.api.specifications.RequestSpecFactory;
import com.dikahadir.api.utils.JsonUtils;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Reusable HTTP layer shared by every feature client.
 *
 * <p>Responsibilities: attach the correct authentication context, serialize payloads,
 * apply a bounded retry for idempotent reads and never leak an unhandled connection
 * error to the test layer.</p>
 */
public abstract class BaseApiClient {

    private static final Logger LOG = LoggerFactory.getLogger(BaseApiClient.class);

    protected final Role role;

    protected BaseApiClient(Role role) {
        this.role = role;
    }

    protected RequestSpecification request() {
        if (role == null) {
            return RequestSpecFactory.anonymous();
        }
        return RequestSpecFactory.authenticated(SessionManager.get(role));
    }

    protected RequestSpecification request(UserSession session) {
        return RequestSpecFactory.authenticated(session);
    }

    protected Response get(String path) {
        return get(path, Collections.emptyMap(), Collections.emptyMap());
    }

    protected Response get(String path, Map<String, ?> queryParams) {
        return get(path, Collections.emptyMap(), queryParams);
    }

    protected Response get(String path, Map<String, ?> pathParams, Map<String, ?> queryParams) {
        return execute(() -> {
            RequestSpecification spec = request();
            if (!pathParams.isEmpty()) {
                spec.pathParams(pathParams);
            }
            if (!queryParams.isEmpty()) {
                spec.queryParams(queryParams);
            }
            return spec.get(path);
        }, true);
    }

    protected Response getAs(UserSession session, String path, Map<String, ?> queryParams) {
        return execute(() -> {
            RequestSpecification spec = request(session);
            if (!queryParams.isEmpty()) {
                spec.queryParams(queryParams);
            }
            return spec.get(path);
        }, true);
    }

    protected Response getAnonymous(String path, Map<String, ?> queryParams) {
        return execute(() -> {
            RequestSpecification spec = RequestSpecFactory.anonymous();
            if (!queryParams.isEmpty()) {
                spec.queryParams(queryParams);
            }
            return spec.get(path);
        }, true);
    }

    protected Response post(String path, Object body) {
        return execute(() -> request()
                .body(serialize(body))
                .post(path), false);
    }

    protected Response patch(String path, Map<String, ?> pathParams, Object body) {
        return execute(() -> {
            RequestSpecification spec = request();
            if (!pathParams.isEmpty()) {
                spec.pathParams(pathParams);
            }
            return spec.body(serialize(body)).patch(path);
        }, false);
    }

    protected Response delete(String path, Map<String, ?> pathParams) {
        return execute(() -> {
            RequestSpecification spec = request();
            if (!pathParams.isEmpty()) {
                spec.pathParams(pathParams);
            }
            return spec.delete(path);
        }, false);
    }

    protected Response postAnonymous(String path, Object body) {
        return execute(() -> RequestSpecFactory.anonymous()
                .body(serialize(body))
                .post(path), false);
    }

    private String serialize(Object body) {
        if (body == null) {
            return "";
        }
        return body instanceof String text ? text : JsonUtils.toJson(body);
    }

    /**
     * Executes the call, retrying only idempotent requests that fail with a transient
     * edge/proxy status (502, 503, 504) or a transport error.
     *
     * <p>Retries are bounded by {@code http.retry.max} and each wait is multiplied by the
     * attempt number so a struggling environment is not hammered.</p>
     */
    private Response execute(Supplier<Response> call, boolean idempotent) {
        int maxRetries = Math.max(0, ConfigManager.getInt("http.retry.max"));
        long backoffMs = Math.max(0, ConfigManager.getInt("http.retry.backoff.ms"));
        RuntimeException lastError = null;

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                Response response = call.get();
                if (idempotent && attempt < maxRetries && isTransient(response.statusCode())) {
                    LOG.warn("Transient HTTP {} received (attempt {}/{}), retrying in {} ms",
                            response.statusCode(), attempt + 1, maxRetries + 1, backoffMs * (attempt + 1));
                    sleep(backoffMs * (attempt + 1));
                    continue;
                }
                return response;
            } catch (RuntimeException e) {
                lastError = e;
                if (!idempotent || attempt == maxRetries) {
                    throw e;
                }
                LOG.warn("Transport error on attempt {}/{} ({}), retrying in {} ms",
                        attempt + 1, maxRetries + 1, e.toString(), backoffMs * (attempt + 1));
                sleep(backoffMs * (attempt + 1));
            }
        }
        throw lastError != null ? lastError : new IllegalStateException("Request could not be executed");
    }

    private boolean isTransient(int statusCode) {
        return statusCode == 502 || statusCode == 503 || statusCode == 504;
    }

    private void sleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting to retry", e);
        }
    }
}
