package com.dikahadir.api.endpoints;

/**
 * Employee self service request endpoints: permit, off permit, correction, sick, leave and overtime.
 */
public final class RequestEndpoints {

    public static final String ACTIVITY = "/api/activity";
    public static final String LATE_PERMIT = "/api/permit/late-permit";
    public static final String EARLY_PERMIT = "/api/permit/early-permit";
    public static final String OFF_PERMIT = "/api/off-permit";
    public static final String ACTIVITY_CORRECTION = "/api/activity-correction";
    public static final String SICK = "/api/sick";
    public static final String LEAVE = "/api/leave";
    public static final String CANCEL_LEAVE = "/api/cancel/leave";
    public static final String OVERTIME = "/api/overtime";

    private RequestEndpoints() {
    }
}
