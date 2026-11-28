package com.dikahadir.api.assertions;

import com.dikahadir.api.models.responses.ApiError;
import com.dikahadir.api.models.responses.PagedResponse;
import com.dikahadir.api.utils.SensitiveDataMasker;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reusable, readable assertions for the HTTP contract.
 *
 * <p>Every assertion embeds the (masked) response body in the failure message so that a
 * failing build can be triaged without re-running the suite.</p>
 */
public final class ApiAssertions {

    private static final int FAILURE_BODY_LIMIT = 600;

    private ApiAssertions() {
    }

    public static void assertStatus(Response response, int expectedStatus) {
        Allure.step("Verify HTTP status is " + expectedStatus,
                () -> assertThat(response.statusCode())
                        .as("HTTP status for request (body: %s)", body(response))
                        .isEqualTo(expectedStatus));
    }

    public static void assertStatusIn(Response response, int... expectedStatuses) {
        Allure.step("Verify HTTP status is one of " + List.of(boxed(expectedStatuses)),
                () -> assertThat(response.statusCode())
                        .as("HTTP status for request (body: %s)", body(response))
                        .isIn(boxed(expectedStatuses)));
    }

    public static void assertContentTypeJson(Response response) {
        assertThat(response.contentType()).as("Content-Type").contains("json");
    }

    public static void assertJsonPath(Response response, String jsonPath, Object expected) {
        Allure.step("Verify JSON field '" + jsonPath + "' equals " + expected, () -> {
            Object actual = response.jsonPath().get(jsonPath);
            assertThat(actual)
                    .as("JSON field '%s' (body: %s)", jsonPath, body(response))
                    .isEqualTo(expected);
        });
    }

    public static void assertJsonPathNotNull(Response response, String jsonPath) {
        Allure.step("Verify JSON field '" + jsonPath + "' is present", () -> {
            Object actual = response.jsonPath().get(jsonPath);
            assertThat(actual)
                    .as("JSON field '%s' must not be null (body: %s)", jsonPath, body(response))
                    .isNotNull();
        });
    }

    public static void assertSuccessTrue(Response response) {
        Allure.step("Verify response reports success=true", () -> {
            Object successFlag = response.jsonPath().get("success");
            assertThat(successFlag)
                    .as("success flag (body: %s)", body(response))
                    .isEqualTo(Boolean.TRUE);
        });
    }

    public static void assertMessageContains(Response response, String expectedFragment) {
        Allure.step("Verify message contains '" + expectedFragment + "'", () -> {
            String message = response.jsonPath().getString("message");
            assertThat(message)
                    .as("message (body: %s)", body(response))
                    .isNotNull()
                    .containsIgnoringCase(expectedFragment);
        });
    }

    /**
     * Verifies the Hapi style error envelope by name and code, independent of the HTTP
     * status which is asserted separately.
     */
    public static void assertErrorEnvelope(Response response, String expectedName, int expectedCode) {
        Allure.step("Verify error envelope name=" + expectedName + " code=" + expectedCode, () -> {
            ApiError error = response.as(ApiError.class);
            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(error.name())
                    .as("error name (body: %s)", body(response))
                    .isEqualTo(expectedName);
            softly.assertThat(error.code())
                    .as("error code (body: %s)", body(response))
                    .isEqualTo(expectedCode);
            softly.assertAll();
        });
    }

    public static void assertPagedEnvelope(Response response) {
        Allure.step("Verify paginated envelope (total/limit/skip/data)", () -> {
            assertThat(response.contentType())
                    .as("Content-Type must be JSON for a paginated envelope (body: %s)", body(response))
                    .contains("json");

            PagedResponse paged;
            try {
                paged = response.as(PagedResponse.class);
            } catch (RuntimeException e) {
                throw new AssertionError("Response body is not the documented paginated envelope "
                        + "{total,limit,skip,data}: " + body(response), e);
            }

            assertThat(paged.total())
                    .as("total field (body: %s)", body(response))
                    .isNotNull();
            assertThat(paged.data())
                    .as("data array (body: %s)", body(response))
                    .isNotNull();
        });
    }

    public static void assertEmptyData(Response response) {
        Allure.step("Verify data collection is empty", () -> {
            List<Object> data = response.jsonPath().getList("data");
            assertThat(data)
                    .as("data (body: %s)", body(response))
                    .isNotNull()
                    .isEmpty();
        });
    }

    public static void assertResponseTimeBelow(Response response, long maxMillis) {
        Allure.step("Verify response time is below " + maxMillis + " ms",
                () -> assertThat(response.getTime())
                        .as("response time")
                        .isLessThan(maxMillis));
    }

    public static void assertBinaryPayload(Response response) {
        Allure.step("Verify a non-empty binary payload is returned", () -> {
            byte[] bytes = response.getBody().asByteArray();
            assertThat(bytes).as("binary payload").isNotNull();
            assertThat(bytes.length).as("binary payload size").isPositive();
        });
    }

    public static void assertHeaderPresent(Response response, String headerName) {
        Allure.step("Verify response header '" + headerName + "' is present", () ->
                assertThat(response.getHeaders().hasHeaderWithName(headerName))
                        .as("header '%s'", headerName)
                        .isTrue());
    }

    private static String body(Response response) {
        try {
            return SensitiveDataMasker.truncate(
                    SensitiveDataMasker.maskBody(response.getBody().asString()), FAILURE_BODY_LIMIT);
        } catch (RuntimeException e) {
            return "<unavailable: " + e.getClass().getSimpleName() + ">";
        }
    }

    private static Integer[] boxed(int[] values) {
        Integer[] boxed = new Integer[values.length];
        for (int i = 0; i < values.length; i++) {
            boxed[i] = values[i];
        }
        return boxed;
    }
}
