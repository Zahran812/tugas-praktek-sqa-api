package com.dikahadir.api.clients;

import com.dikahadir.api.constants.Role;
import com.dikahadir.api.endpoints.AttendanceEndpoints;
import com.dikahadir.api.endpoints.RequestEndpoints;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Self service attendance operations for the employee application (ESS-ATT / ESS-HIS).
 */
public class AttendanceClient extends BaseApiClient {

    public AttendanceClient(Role role) {
        super(role);
    }

    public Response lastActivity() {
        return get(AttendanceEndpoints.LAST_ACTIVITY);
    }

    public Response requestActivity(Map<String, ?> body) {
        return post(AttendanceEndpoints.REQUEST_ACTIVITY, body);
    }

    public Response clockIn(String latitude, String longitude, String photo, String timeZone) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("latitude", latitude);
        body.put("longitude", longitude);
        body.put("check_in_photo", photo);
        body.put("time_zone", timeZone);
        body.put("request_type", "IN");
        return post(AttendanceEndpoints.REQUEST_ACTIVITY, body);
    }

    public Response clockOut(String notes, String timeOutIso) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("request_type", "OUT");
        body.put("notes", notes);
        body.put("time_out", timeOutIso);
        return post(AttendanceEndpoints.REQUEST_ACTIVITY, body);
    }

    public Response summary(String month, String year) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("month", month);
        query.put("Year", year);
        return get(AttendanceEndpoints.SUMMARY, query);
    }

    public Response activityHistory(String userId, int limit, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("user_id", userId);
        query.put("$limit", limit);
        query.put("$skip", skip);
        return get(RequestEndpoints.ACTIVITY, query);
    }
}
