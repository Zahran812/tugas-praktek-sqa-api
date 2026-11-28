package com.dikahadir.api.clients;

import com.dikahadir.api.constants.Role;
import com.dikahadir.api.endpoints.ManagementEndpoints;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Master data and user management operations (ADM-MGT cases).
 */
public class ManagementClient extends BaseApiClient {

    public ManagementClient(Role role) {
        super(role);
    }

    public Response users(int limit, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("$limit", limit);
        query.put("$skip", skip);
        query.put("$sort[createdAt]", -1);
        return get(ManagementEndpoints.USERS, query);
    }

    public Response users(Map<String, ?> query) {
        return get(ManagementEndpoints.USERS, query);
    }

    /**
     * Same collection without the sorting operator, used to isolate whether a 500 comes
     * from the endpoint itself or from the {@code $sort} query operator.
     */
    public Response usersWithoutSort(int limit, int skip) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("$limit", limit);
        query.put("$skip", skip);
        return get(ManagementEndpoints.USERS, query);
    }

    public Response exportUsers(boolean activeOnly) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("is_active", activeOnly);
        return get(ManagementEndpoints.EXPORT_USERS, query);
    }

    public Response deleteUser(String userId) {
        return delete(ManagementEndpoints.USER_BY_ID, Map.of("id", userId));
    }

    public Response divisions() {
        return get(ManagementEndpoints.DIVISION);
    }

    public Response createDivision(String name) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        return post(ManagementEndpoints.DIVISION, body);
    }

    public Response departments() {
        return get(ManagementEndpoints.DEPARTEMENTS);
    }

    public Response positions() {
        return get(ManagementEndpoints.POSITION);
    }

    public Response locations() {
        return get(ManagementEndpoints.LOCATIONS);
    }

    public Response createSchedule(String name, String type, String effectiveDate, List<String> workdays) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("type", type);
        body.put("effective_date", effectiveDate);
        body.put("workday", workdays);
        return post(ManagementEndpoints.SCHEDULE, body);
    }

    public Response deleteSchedule(String scheduleId) {
        return delete(ManagementEndpoints.SCHEDULE_BY_ID, Map.of("id", scheduleId));
    }

    public Response createUnitLeaveRule(String unitLeaveId, int quota, int maxConsecutive) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("unit_leave_id", unitLeaveId);
        body.put("quota", quota);
        body.put("max_consecutive", maxConsecutive);
        return post(ManagementEndpoints.UNIT_LEAVE_RULES, body);
    }

    public Response deleteUnitLeaveRule(String ruleId) {
        return delete(ManagementEndpoints.UNIT_LEAVE_RULE_BY_ID, Map.of("id", ruleId));
    }
}
