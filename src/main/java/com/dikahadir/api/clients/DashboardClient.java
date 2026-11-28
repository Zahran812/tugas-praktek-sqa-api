package com.dikahadir.api.clients;

import com.dikahadir.api.constants.Role;
import com.dikahadir.api.endpoints.DashboardEndpoints;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dashboard landing page and "Pending" queue reads (ADM-DSH cases).
 */
public class DashboardClient extends BaseApiClient {

    public DashboardClient(Role role) {
        super(role);
    }

    public Response pendingOvertime(String startDate, String endDate, int limit, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("start_date", startDate);
        query.put("end_date", endDate);
        query.put("$limit", limit);
        query.put("$skip", skip);
        return get(DashboardEndpoints.PENDING_OVERTIME, query);
    }

    public Response pendingOvertime(Map<String, ?> query) {
        return get(DashboardEndpoints.PENDING_OVERTIME, query);
    }

    public Response pendingLeave(String userId, int limit) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("$or[0][upliner_id]", userId);
        query.put("$or[1][upliner2_id]", userId);
        query.put("$limit", limit);
        return get(DashboardEndpoints.PENDING_LEAVE, query);
    }

    public Response pendingLeave(Map<String, ?> query) {
        return get(DashboardEndpoints.PENDING_LEAVE, query);
    }

    public Response pendingActivityCorrection(String startDate, String endDate, int limit) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("start_date", startDate);
        query.put("end_date", endDate);
        query.put("$limit", limit);
        return get(DashboardEndpoints.PENDING_ACTIVITY_CORRECTION, query);
    }

    /**
     * Reads the correction queue from the endpoint the application actually serves.
     */
    public Response pendingActivityCorrectionLive(String startDate, String endDate, int limit) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("start_date", startDate);
        query.put("end_date", endDate);
        query.put("$limit", limit);
        return get(DashboardEndpoints.PENDING_ACTIVITY_CORRECTION_LIVE, query);
    }
}
