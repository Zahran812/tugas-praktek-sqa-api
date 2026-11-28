package com.dikahadir.api.tests.data;

import com.dikahadir.api.auth.AuthClient;
import com.dikahadir.api.auth.RsaPasswordEncryptor;
import com.dikahadir.api.utils.JsonUtils;
import com.dikahadir.api.utils.SensitiveDataMasker;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Data driven validation matrix for {@code POST /api/login}.
 *
 * <p>Beyond the SIT document, every malformed credential payload must be rejected as a
 * client error (4xx) and must never surface internal implementation details. The cases are
 * supplied by {@code testdata/login-validation-cases.json} through a TestNG
 * {@link DataProvider}.</p>
 */
@Epic("HADIR SIT API")
@Feature("Admin - Validasi Input (data driven)")
public class LoginValidationDataDrivenTest {

    private static final String CASES_RESOURCE = "testdata/login-validation-cases.json";

    /**
     * Internal markers that must never reach an API consumer.
     */
    private static final String[] INTERNAL_LEAK_MARKERS = {
            "WHERE parameter", "Illegal arguments", "Sequelize", "at io.", "node_modules", "SQL"
    };

    @DataProvider(name = "loginValidationCases")
    public Object[][] loginValidationCases() throws IOException {
        LoginValidationCase[] cases = JsonUtils.mapper()
                .readValue(readResource(), LoginValidationCase[].class);

        Object[][] rows = new Object[cases.length][1];
        for (int i = 0; i < cases.length; i++) {
            rows[i][0] = cases[i];
        }
        return rows;
    }

    @Test(dataProvider = "loginValidationCases", groups = {"validation"})
    @Story("Matriks validasi payload login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi payload login yang tidak valid ditolak sebagai client error (4xx) "
            + "dan tidak membocorkan detail internal.")
    public void invalidLoginPayloadIsRejectedAsClientError(LoginValidationCase testCase) {
        Allure.parameter("case", testCase.id());
        Allure.parameter("scenario", testCase.description());

        Response response = send(testCase);

        assertThat(response.statusCode())
                .as("Invalid payload '%s' must be rejected with 4xx, not %d (body: %s)",
                        testCase.description(), response.statusCode(), maskedBody(response))
                .isBetween(400, 499);

        String body = response.getBody().asString();
        for (String marker : INTERNAL_LEAK_MARKERS) {
            assertThat(body)
                    .as("Response for '%s' must not expose internal detail '%s'",
                            testCase.description(), marker)
                    .doesNotContain(marker);
        }
    }

    private Response send(LoginValidationCase testCase) {
        if (testCase.rawBody() != null) {
            return AuthClient.loginRawBody(testCase.rawBody());
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", testCase.email());
        body.put("encPass", resolveEncPass(testCase.encPass()));
        body.put("strategy", testCase.strategy());

        return AuthClient.loginRawBody(JsonUtils.toJsonWithoutNulls(body));
    }

    private String resolveEncPass(String configured) {
        if (configured == null) {
            return null;
        }
        if (configured.equals("<RSA_WRONG_PASSWORD>")) {
            return RsaPasswordEncryptor.encrypt("WrongPassword!2026");
        }
        return configured;
    }

    private String maskedBody(Response response) {
        try {
            return SensitiveDataMasker.truncate(
                    SensitiveDataMasker.maskBody(response.getBody().asString()), 300);
        } catch (RuntimeException e) {
            return "<unavailable>";
        }
    }

    private String readResource() throws IOException {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(CASES_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Classpath resource is missing: " + CASES_RESOURCE);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
