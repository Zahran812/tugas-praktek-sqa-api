package com.dikahadir.api.endpoints;

/**
 * Approval action endpoints (ADM-APP cases).
 */
public final class ApprovalEndpoints {

    public static final String OVERTIME_BY_ID = "/api/approval/overtime/{id}";
    public static final String LEAVE_BY_ID = "/api/approval/leave/{id}";
    public static final String ACTIVITY_CORRECTION_BY_ID = "/api/approval-activity-correction/{id}";

    private ApprovalEndpoints() {
    }
}
