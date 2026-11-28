package com.dikahadir.api.models.responses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Successful login payload.
 *
 * <p>Note: the live API returns {@code role} only for administrators; employee accounts
 * return {@code role = null} together with {@code employee_type} and {@code isLeader}.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LoginResponse(
        Boolean success,
        String message,
        String role,
        Map<String, Object> level,
        @JsonProperty("employee_type") String employeeType,
        @JsonProperty("isLeader") Boolean leader) {

    public boolean isLeader() {
        return Boolean.TRUE.equals(leader);
    }
}
