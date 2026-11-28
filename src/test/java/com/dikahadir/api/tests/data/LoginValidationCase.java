package com.dikahadir.api.tests.data;

/**
 * One row of the data driven login validation matrix.
 *
 * <p>Fields are nullable by design: a validation scenario may intentionally omit a field
 * or send the whole body as a non JSON string.</p>
 */
public record LoginValidationCase(
        String id,
        String description,
        String email,
        String encPass,
        String strategy,
        String rawBody) {
}
