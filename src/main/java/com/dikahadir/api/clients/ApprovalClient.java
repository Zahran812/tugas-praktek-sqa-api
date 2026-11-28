package com.dikahadir.api.clients;

import com.dikahadir.api.constants.Role;
import com.dikahadir.api.endpoints.ApprovalEndpoints;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Approval decisions performed by the administrator (ADM-APP cases).
 */
public class ApprovalClient extends BaseApiClient {

    public ApprovalClient(Role role) {
        super(role);
    }

    public Response decideOvertime(String overtimeId, boolean approved, String rejectNotes) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("is_approved", approved);
        if (rejectNotes != null) {
            body.put("reject_notes", rejectNotes);
        }
        return patch(ApprovalEndpoints.OVERTIME_BY_ID, Map.of("id", overtimeId), body);
    }

    public Response decideLeave(String leaveId, boolean approved, String rejectNotes) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("is_approved", approved);
        if (rejectNotes != null) {
            body.put("reject_notes", rejectNotes);
        }
        return patch(ApprovalEndpoints.LEAVE_BY_ID, Map.of("id", leaveId), body);
    }

    public Response decideActivityCorrection(String correctionId, boolean approve,
                                             String rejectReason, String approvedBy) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("is_approve", approve);
        if (rejectReason != null) {
            body.put("reject_reason", rejectReason);
        }
        if (approvedBy != null) {
            body.put("approved_by", approvedBy);
        }
        return patch(ApprovalEndpoints.ACTIVITY_CORRECTION_BY_ID, Map.of("id", correctionId), body);
    }
}
