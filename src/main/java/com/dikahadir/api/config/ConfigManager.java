package com.dikahadir.api.config;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/**
 * Central configuration source for the framework.
 *
 * <p>Resolution order (first match wins):</p>
 * <ol>
 *   <li>JVM system property, e.g. {@code -Dbase.url=https://host}</li>
 *   <li>Operating system environment variable, e.g. {@code BASE_URL}</li>
 *   <li>Local {@code .env} file in the project root (never committed with real secrets)</li>
 *   <li>Framework default</li>
 * </ol>
 *
 * <p>Secrets are never printed by this class; {@link #describe()} returns a masked view.</p>
 */
public final class ConfigManager {

    private static final String ENV_FILE = ".env";
    private static final Properties FILE_PROPERTIES = new Properties();
    private static final Properties DEFAULTS = new Properties();

    static {
        DEFAULTS.setProperty("base.url", "https://magang.dikahadir.com");
        DEFAULTS.setProperty("environment", "dev");
        DEFAULTS.setProperty("session.cookie.name", "hadir_web_magang");
        DEFAULTS.setProperty("http.timeout.ms", "30000");
        DEFAULTS.setProperty("http.retry.max", "2");
        DEFAULTS.setProperty("http.retry.backoff.ms", "2000");
        DEFAULTS.setProperty("http.log.enabled", "true");
        DEFAULTS.setProperty("auth.admin.email", "admin@hadir.com");
        DEFAULTS.setProperty("auth.pkwt.email", "hadirsqa1@gmail.com");
        DEFAULTS.setProperty("auth.mitra.email", "cill2@gmail.com");
        DEFAULTS.setProperty("api.login.path", "/api/login");
        // Public key published by the HADIR web client (used to build the RSA-OAEP encPass).
        DEFAULTS.setProperty("rsa.public.key",
                "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA11bOmpMbzeh4wj/Yp5yl"
                        + "ssthMi4/y5ObnCGhnJtDP9cNzIU1OoJING5ozQvJ6r1ahtXCgMrCMClECaDoVmSX"
                        + "sWERX5Hr03yBsRw6KH99MDTrjGZqvtOt1GJRElyLIEc6qdfeZwiJmYv1IedyymD9"
                        + "ophzhbld8KK0WOWmyyHpk+gyutiYTXWW8OSIt4PF9Tws/6tAXcCzyNX4CTY+c1fZ"
                        + "QJOwhpwMnkzNguiD0ewrMv5oina8k4H5H7n0K4hcc/G2uilxLRygHr0CZ/1epA/k"
                        + "8JC4sxi8ud88TanTl4nU/2Cg145boVHvb54m0hPD792Y8CsvVkT0a+kfVANipSXC"
                        + "+wIDAQAB");
        loadEnvFile();
    }

    private ConfigManager() {
    }

    private static void loadEnvFile() {
        Path path = Paths.get(ENV_FILE);
        if (!Files.isRegularFile(path)) {
            return;
        }
        try (Reader reader = new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8)) {
            FILE_PROPERTIES.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + ENV_FILE, e);
        }
    }

    /**
     * Resolves a configuration value using the documented precedence rules.
     */
    public static String get(String key) {
        String systemProperty = System.getProperty(key);
        if (isPresent(systemProperty)) {
            return systemProperty.trim();
        }
        for (String candidate : candidateNames(key)) {
            String envValue = System.getenv(candidate);
            if (isPresent(envValue)) {
                return envValue.trim();
            }
            String fileValue = FILE_PROPERTIES.getProperty(candidate);
            if (isPresent(fileValue)) {
                return fileValue.trim();
            }
        }
        return DEFAULTS.getProperty(key);
    }

    /**
     * {@code auth.admin.email} is looked up as {@code AUTH_ADMIN_EMAIL} and, for
     * convenience with the shared {@code .env} file, also as {@code ADMIN_EMAIL}.
     */
    private static List<String> candidateNames(String key) {
        List<String> candidates = new ArrayList<>(2);
        candidates.add(toEnvName(key));
        if (key.startsWith("auth.")) {
            candidates.add(toEnvName(key.substring("auth.".length())));
        }
        return candidates;
    }

    public static String require(String key) {
        String value = get(key);
        if (!isPresent(value)) {
            throw new IllegalStateException("Missing required configuration: " + key
                    + " (set it as -D" + key + ", env " + toEnvName(key) + ", or in " + ENV_FILE + ")");
        }
        return value;
    }

    public static int getInt(String key) {
        return Integer.parseInt(require(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String baseUrl() {
        String url = require("base.url");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static Environment environment() {
        return Environment.fromLabel(get("environment"));
    }

    public static boolean hasCredential(String rolePrefix) {
        return isPresent(get("auth." + rolePrefix + ".email")) && isPresent(get("auth." + rolePrefix + ".password"));
    }

    /**
     * Masked diagnostic view, safe to attach to reports.
     */
    public static String describe() {
        return "baseUrl=" + baseUrl()
                + ", environment=" + environment().label()
                + ", cookieName=" + get("session.cookie.name")
                + ", timeoutMs=" + get("http.timeout.ms")
                + ", retryMax=" + get("http.retry.max");
    }

    private static String toEnvName(String key) {
        return key.replace('.', '_').replace('-', '_').toUpperCase(Locale.ROOT);
    }

    private static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
