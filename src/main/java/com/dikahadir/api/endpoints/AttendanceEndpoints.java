package com.dikahadir.api.endpoints;

/**
 * Self service attendance endpoints used by the employee application (ESS-ATT / ESS-HIS cases).
 */
public final class AttendanceEndpoints {

    public static final String LAST_ACTIVITY = "/api/activity/user-last-activity";
    public static final String REQUEST_ACTIVITY = "/api/activity/request-activity";
    public static final String SUMMARY = "/api/users/summary";

    private AttendanceEndpoints() {
    }
}
