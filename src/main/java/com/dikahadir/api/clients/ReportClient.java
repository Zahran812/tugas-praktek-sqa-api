package com.dikahadir.api.clients;

import com.dikahadir.api.constants.Role;
import com.dikahadir.api.endpoints.ReportEndpoints;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reporting reads for the administrator "Laporan" menu (ADM-REP cases).
 */
public class ReportClient extends BaseApiClient {

    public ReportClient(Role role) {
        super(role);
    }

    public Response activity(String startDate, String endDate, int limit, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("startDate", startDate);
        query.put("endDate", endDate);
        query.put("$limit", limit);
        query.put("$skip", skip);
        return get(ReportEndpoints.ACTIVITY, query);
    }

    public Response activity(Map<String, ?> query) {
        return get(ReportEndpoints.ACTIVITY, query);
    }

    public Response activityIzin(String createdFrom, String createdTo) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("created_at[$gte]", createdFrom);
        query.put("created_at[$lte]", createdTo);
        return get(ReportEndpoints.ACTIVITY_IZIN, query);
    }

    public Response latePermit(int limit, int skip) {
        return get(ReportEndpoints.LATE_PERMIT, paging(limit, skip));
    }

    public Response earlyPermit(int limit, int skip) {
        return get(ReportEndpoints.EARLY_PERMIT, paging(limit, skip));
    }

    public Response leave(int limit, int skip) {
        return get(ReportEndpoints.LEAVE, paging(limit, skip));
    }

    public Response sick(int limit, int skip) {
        return get(ReportEndpoints.SICK, paging(limit, skip));
    }

    public Response overtime(int limit, int skip) {
        return get(ReportEndpoints.OVERTIME, paging(limit, skip));
    }

    public Response approvedOvertime(int limit, int skip) {
        return get(ReportEndpoints.OVERTIME_APPROVED_BY_ADMIN, paging(limit, skip));
    }

    public Response shiftings(int limit, int skip) {
        return get(ReportEndpoints.SHIFTINGS, paging(limit, skip));
    }

    /**
     * Reads the shifting report from the endpoint the application actually serves.
     */
    public Response shiftingsLive(int limit, int skip) {
        return get(ReportEndpoints.SHIFTINGS_LIVE, paging(limit, skip));
    }

    public Response meetingRoomRequests(int limit, int skip) {
        return get(ReportEndpoints.MEETING_ROOM_REQUEST, paging(limit, skip));
    }

    public Response businessTrips(int limit, int skip) {
        return get(ReportEndpoints.BUSINESS_TRIPS, paging(limit, skip));
    }

    public Response activityCorrections(int limit, int skip) {
        return get(ReportEndpoints.ACTIVITY_CORRECTION, paging(limit, skip));
    }

    public Response offPermits(int limit, int skip) {
        return get(ReportEndpoints.OFF_PERMIT, paging(limit, skip));
    }

    public Response updateOffPermitStatus(String id, String status) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        return patch(ReportEndpoints.OFF_PERMIT_BY_ID, Map.of("id", id), body);
    }

    public Response generateReport(String department, String startDate, String endDate) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("departement", department);
        query.put("startDate", startDate);
        query.put("endDate", endDate);
        return get(ReportEndpoints.GENERATE_REPORT, query);
    }

    public Response exportOvertime(String startDate, String endDate) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("start_date", startDate);
        query.put("end_date", endDate);
        return get(ReportEndpoints.EXPORT_OVERTIME, query);
    }

    private Map<String, Object> paging(int limit, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("$limit", limit);
        query.put("$skip", skip);
        return query;
    }
}
