package com.dikahadir.api.models.responses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

/**
 * Standard paginated collection returned by most reporting endpoints.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PagedResponse(
        Long total,
        Integer limit,
        Integer skip,
        List<Map<String, Object>> data) {
}
