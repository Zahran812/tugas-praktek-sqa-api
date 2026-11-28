package com.dikahadir.api.utils;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Masks credentials before they reach logs or Allure attachments.
 *
 * <p>Masking is intentionally string based so that it also works for non JSON bodies
 * (for example HTML error pages returned by the edge proxy).</p>
 */
public final class SensitiveDataMasker {

    private static final Set<String> SENSITIVE_HEADERS = Set.of(
            "cookie", "set-cookie", "authorization", "proxy-authorization", "x-api-key", "api-key");

    private static final String MASK = "***";

    private static final Pattern JSON_SECRETS = Pattern.compile(
            "(\"(?:encPass|password|passwd|oldPassword|newPassword|token|access_token|refresh_token"
                    + "|check_in_photo|check_out_photo|secret|apiKey|api_key)\"\\s*:\\s*)\"([^\"]*)\"",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern URL_SECRETS = Pattern.compile(
            "((?:token|password|api_key|apikey|secret)=)([^&\\s]+)", Pattern.CASE_INSENSITIVE);

    private static final int MAX_BODY_LENGTH = 20_000;

    private SensitiveDataMasker() {
    }

    public static String maskBody(String body) {
        if (body == null || body.isEmpty()) {
            return "";
        }
        String masked = JSON_SECRETS.matcher(body).replaceAll("$1\"" + MASK + "\"");
        masked = URL_SECRETS.matcher(masked).replaceAll("$1" + MASK);
        return truncate(masked, MAX_BODY_LENGTH);
    }

    public static String maskHeader(String name, String value) {
        if (value == null) {
            return "";
        }
        if (name != null && SENSITIVE_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
            int separator = value.indexOf('=');
            if (separator > 0 && separator < 80) {
                return value.substring(0, separator + 1) + MASK;
            }
            return MASK;
        }
        return truncate(value, 500);
    }

    public static String maskUrl(String url) {
        if (url == null) {
            return "";
        }
        Matcher matcher = URL_SECRETS.matcher(url);
        return matcher.replaceAll("$1" + MASK);
    }

    public static String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength) + "...[truncated " + (value.length() - maxLength) + " chars]";
    }
}
