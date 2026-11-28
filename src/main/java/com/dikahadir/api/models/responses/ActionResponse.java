package com.dikahadir.api.models.responses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Generic success acknowledgement: {@code {"success":true,"message":"..."}}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ActionResponse(Boolean success, String message) {

    public boolean isSuccess() {
        return Boolean.TRUE.equals(success);
    }
}
