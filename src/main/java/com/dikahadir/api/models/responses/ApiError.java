package com.dikahadir.api.models.responses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Hapi style error envelope used consistently by the API:
 * {@code {"name":"NotAuthenticated","message":"...","code":401}}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiError(String name, String message, Integer code, String className) {
}
