package com.dikahadir.api.endpoints;

/**
 * Master data and user management endpoints (ADM-MGT cases).
 */
public final class ManagementEndpoints {

    public static final String USERS = "/api/users";
    public static final String EXPORT_USERS = "/api/users/export-users";
    public static final String USER_BY_ID = "/api/users/{id}";
    public static final String DIVISION = "/api/division";
    public static final String DEPARTEMENTS = "/api/departements";
    public static final String POSITION = "/api/position";
    public static final String LOCATIONS = "/api/locations";
    public static final String SCHEDULE = "/api/schedule";
    public static final String SCHEDULE_BY_ID = "/api/schedule/{id}";
    public static final String UNIT_LEAVE_RULES = "/api/unit-leave-rules";
    public static final String UNIT_LEAVE_RULE_BY_ID = "/api/unit-leave-rules/{id}";

    private ManagementEndpoints() {
    }
}
