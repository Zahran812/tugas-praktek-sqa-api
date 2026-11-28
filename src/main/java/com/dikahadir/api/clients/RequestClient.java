package com.dikahadir.api.clients;

import com.dikahadir.api.constants.Role;
import com.dikahadir.api.endpoints.RequestEndpoints;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Employee self service requests: permit, off permit, correction, sick, leave, overtime.
 */
public class RequestClient extends BaseApiClient {

    public RequestClient(Role role) {
        super(role);
    }

    public Response latePermit(String userId, String lateTimeIn, String reason, String timeZone) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user_id", userId);
        body.put("late_time_in", lateTimeIn);
        body.put("late_reason", reason);
        body.put("time_zone", timeZone);
        return post(RequestEndpoints.LATE_PERMIT, body);
    }

    public Response latePermit(Map<String, ?> body) {
        return post(RequestEndpoints.LATE_PERMIT, body);
    }

    public Response earlyPermit(String userId, String earlyTimeOut, String reason, String timeZone) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user_id", userId);
        body.put("early_time_out", earlyTimeOut);
        body.put("early_leave_reason", reason);
        body.put("time_zone", timeZone);
        return post(RequestEndpoints.EARLY_PERMIT, body);
    }

    public Response offPermit(String dateOff, String reason) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("date_off", dateOff);
        body.put("reason", reason);
        return post(RequestEndpoints.OFF_PERMIT, body);
    }

    public Response activityCorrection(Map<String, ?> body) {
        return post(RequestEndpoints.ACTIVITY_CORRECTION, body);
    }

    public Response activityCorrection(String dateIn, String dateOut, String timeZone, boolean wfh) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("date_in", dateIn);
        body.put("date_out", dateOut);
        body.put("time_zone", timeZone);
        body.put("is_wfh", wfh);
        return post(RequestEndpoints.ACTIVITY_CORRECTION, body);
    }

    public Response sick(Map<String, ?> body) {
        return post(RequestEndpoints.SICK, body);
    }

    public Response sick(String fromDate, String toDate, List<Map<String, Object>> documents) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("request_type", "SICK");
        body.put("sick_request_date_from", fromDate);
        body.put("sick_request_date_to", toDate);
        body.put("time_zone", "+07:00");
        body.put("user_sick_document", documents);
        return post(RequestEndpoints.SICK, body);
    }

    public Response leaves(String userId, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("$or[0][upliner_id]", userId);
        query.put("$or[1][upliner2_id]", userId);
        query.put("$skip", skip);
        return get(RequestEndpoints.LEAVE, query);
    }

    public Response cancelLeave(String leaveId, String reason) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("leave_id", leaveId);
        body.put("reason", reason);
        return post(RequestEndpoints.CANCEL_LEAVE, body);
    }

    public Response overtimes(String userId, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("user_id", userId);
        query.put("$skip", skip);
        return get(RequestEndpoints.OVERTIME, query);
    }

    public Response corrections(String userId, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("user_id", userId);
        query.put("$skip", skip);
        return get(RequestEndpoints.ACTIVITY_CORRECTION, query);
    }

    public Response overtime(Map<String, ?> query) {
        return get(RequestEndpoints.OVERTIME, query);
    }
}
