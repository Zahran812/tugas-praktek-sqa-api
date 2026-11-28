package com.dikahadir.api.endpoints;

/**
 * Reporting endpoints used by the admin "Laporan" menu (ADM-REP cases).
 */
public final class ReportEndpoints {

    public static final String ACTIVITY = "/api/activity";
    public static final String ACTIVITY_IZIN = "/api/activity/izin";
    public static final String LATE_PERMIT = "/api/permit/late-permit";
    public static final String EARLY_PERMIT = "/api/permit/early-permit";
    public static final String LEAVE = "/api/leave";
    public static final String SICK = "/api/sick";
    public static final String OVERTIME = "/api/overtime";
    public static final String OVERTIME_APPROVED_BY_ADMIN = "/api/approval/overtime/approve-admin";
    public static final String SHIFTINGS = "/api/shiftings";

    /**
     * Endpoint yang benar-benar dilayani (dokumen menulis {@code /api/shiftings} yang
     * membalas 500). Dipakai oleh test pembanding agar kapabilitas Laporan Shifting tetap
     * terverifikasi.
     */
    public static final String SHIFTINGS_LIVE = "/api/shifting";
    public static final String MEETING_ROOM_REQUEST = "/api/meeting-room-request";
    public static final String BUSINESS_TRIPS = "/api/approval-business-trips";

    /**
     * Kandidat endpoint live. Dokumen menulis {@code /api/approval-business-trips} (404);
     * path ini tidak membalas 404 sehingga kemungkinan merupakan route yang benar namun
     * sedang lambat/tidak sehat.
     */
    public static final String BUSINESS_TRIPS_LIVE = "/api/approval/business-trip";
    public static final String ACTIVITY_CORRECTION = "/api/activity-correction";
    public static final String OFF_PERMIT = "/api/off-permit";
    public static final String OFF_PERMIT_BY_ID = "/api/off-permit/{id}";
    public static final String GENERATE_REPORT = "/api/client/generate-report";
    public static final String EXPORT_OVERTIME = "/api/overtime/export-overtime";

    private ReportEndpoints() {
    }
}
