package com.dikahadir.api.utils;

import io.restassured.response.Response;
import org.testng.SkipException;

import java.util.List;

/**
 * Extracts identifiers from live responses so that chained scenarios (approve, update,
 * delete) operate on real records instead of the placeholder ids used in the SIT document.
 */
public final class IdExtractor {

    private IdExtractor() {
    }

    public static String firstId(Response response) {
        return idAt(response, 0);
    }

    public static String idAt(Response response, int index) {
        try {
            List<String> ids = response.jsonPath().getList("data.id");
            if (ids != null && ids.size() > index) {
                return ids.get(index);
            }
        } catch (RuntimeException ignored) {
            // fall through
        }
        if (index == 0) {
            try {
                Object single = response.jsonPath().get("id");
                if (single != null) {
                    return String.valueOf(single);
                }
            } catch (RuntimeException ignored) {
                // fall through
            }
        }
        return null;
    }

    /**
     * Resolves an id and aborts the scenario with an explicit skip when the environment
     * has no eligible record. Skipping is honest: asserting on fabricated data would not be.
     */
    public static String requireFirstId(Response response, String context) {
        String id = firstId(response);
        if (id == null || id.isBlank()) {
            throw new SkipException("No eligible record available for: " + context
                    + " - scenario cannot run without real data in the target environment");
        }
        return id;
    }

    public static long total(Response response) {
        try {
            Integer total = response.jsonPath().getInt("total");
            return total == null ? -1 : total;
        } catch (RuntimeException e) {
            return -1;
        }
    }
}
