package com.dikahadir.api.constants;

/**
 * Application roles used to obtain and reuse authenticated sessions.
 */
public enum Role {

    ADMIN("admin", "Administrator", "Dashboard Admin"),
    EMPLOYEE_PKWT("pkwt", "Karyawan PKWT", "Aplikasi Karyawan"),
    EMPLOYEE_MITRA("mitra", "Karyawan Mitra", "Aplikasi Karyawan");

    private final String credentialPrefix;
    private final String label;
    private final String application;

    Role(String credentialPrefix, String label, String application) {
        this.credentialPrefix = credentialPrefix;
        this.label = label;
        this.application = application;
    }

    public String credentialPrefix() {
        return credentialPrefix;
    }

    public String label() {
        return label;
    }

    public String application() {
        return application;
    }

    public String emailKey() {
        return "auth." + credentialPrefix + ".email";
    }

    public String passwordKey() {
        return "auth." + credentialPrefix + ".password";
    }
}
