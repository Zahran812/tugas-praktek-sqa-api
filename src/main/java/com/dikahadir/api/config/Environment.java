package com.dikahadir.api.config;

/**
 * Target application environments supported by the framework.
 *
 * <p>The base URL is resolved by {@link ConfigManager} so that no environment specific
 * value is ever hardcoded inside tests or clients.</p>
 */
public enum Environment {

    DEV("dev"),
    STAGING("staging"),
    PRODUCTION("production");

    private final String label;

    Environment(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Environment fromLabel(String value) {
        if (value == null || value.isBlank()) {
            return DEV;
        }
        for (Environment environment : values()) {
            if (environment.label.equalsIgnoreCase(value.trim())) {
                return environment;
            }
        }
        throw new IllegalArgumentException("Unknown environment: " + value);
    }
}
