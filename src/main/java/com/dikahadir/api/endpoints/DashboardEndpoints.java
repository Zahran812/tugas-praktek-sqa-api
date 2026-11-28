package com.dikahadir.api.endpoints;

/**
 * Dashboard landing page and "Pending" approval queue endpoints (ADM-DSH cases).
 */
public final class DashboardEndpoints {

    public static final String PENDING_OVERTIME = "/api/approval/overtime";
    public static final String PENDING_LEAVE = "/api/approval/leave";

    /**
     * Endpoint as written in the SIT document. It currently answers 404, which is reported
     * as a documentation finding; see {@link #PENDING_ACTIVITY_CORRECTION_LIVE}.
     */
    public static final String PENDING_ACTIVITY_CORRECTION = "/api/approval-activity-correction";

    /**
     * Endpoint actually served by the application, used by the approval chain so that the
     * correction workflow can still be verified end to end.
     */
    public static final String PENDING_ACTIVITY_CORRECTION_LIVE = "/api/approval/activity-correction";

    private DashboardEndpoints() {
    }
}
