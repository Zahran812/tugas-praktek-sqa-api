package com.dikahadir.api.models.responses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Profile returned by {@code GET /api/user} for an authenticated session.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserProfileResponse(
        String id,
        String fullname,
        String email,
        String photo,
        String role,
        String companyId,
        Map<String, Object> jobLevel,
        @JsonProperty("employee_type") String employeeType) {
}
