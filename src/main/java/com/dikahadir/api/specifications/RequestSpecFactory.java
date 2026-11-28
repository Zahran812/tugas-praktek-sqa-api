package com.dikahadir.api.specifications;

import com.dikahadir.api.auth.UserSession;
import com.dikahadir.api.config.ConfigManager;
import com.dikahadir.api.filters.AllureAttachmentFilter;
import com.dikahadir.api.filters.ApiLoggingFilter;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;

/**
 * Single source of truth for request specifications.
 *
 * <p>Every request carries a browser-like {@code User-Agent} because the target
 * environment sits behind a Web Application Firewall that rejects default HTTP client
 * signatures with an HTML 403 page.</p>
 */
public final class RequestSpecFactory {

    /**
     * The WAF in front of the staging environment blocks non browser signatures.
     */
    private static final String BROWSER_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36";

    private RequestSpecFactory() {
    }

    public static RequestSpecification login() {
        return base()
                .header("Referer", ConfigManager.baseUrl() + "/authentication/login");
    }

    public static RequestSpecification anonymous() {
        return base()
                .header("Referer", ConfigManager.baseUrl() + "/authentication/login");
    }

    public static RequestSpecification authenticated(UserSession session) {
        return base()
                .header("Cookie", session.cookieHeader())
                .header("Referer", refererFor(session));
    }

    private static RequestSpecification base() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.baseUrl())
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .addHeader("User-Agent", BROWSER_USER_AGENT)
                .addHeader("Origin", ConfigManager.baseUrl())
                .addHeader("Accept-Language", "id-ID,id;q=0.9,en;q=0.8")
                .setConfig(restAssuredConfig());

        if (ConfigManager.getBoolean("http.log.enabled")) {
            builder.addFilter(new AllureAttachmentFilter());
            builder.addFilter(new ApiLoggingFilter());
        }

        // Wrapping with given() is required: a bare RequestSpecBuilder.build() leaves the
        // internal assertion closure null, which fails at request execution time.
        return RestAssured.given().spec(builder.build());
    }

    private static String refererFor(UserSession session) {
        String path = session.role() == com.dikahadir.api.constants.Role.ADMIN
                ? "/dashboards/dashboard"
                : "/apps/absent";
        return ConfigManager.baseUrl() + path;
    }

    private static RestAssuredConfig restAssuredConfig() {
        int timeout = ConfigManager.getInt("http.timeout.ms");
        return RestAssured.config().httpClient(HttpClientConfig.httpClientConfig()
                .setParam("http.connection.timeout", timeout)
                .setParam("http.socket.timeout", timeout)
                .setParam("http.connection-manager.timeout", (long) timeout)
                .setParam("http.retry", false));
    }
}
