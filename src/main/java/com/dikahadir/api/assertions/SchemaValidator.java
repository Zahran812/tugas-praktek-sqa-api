package com.dikahadir.api.assertions;

import io.qameta.allure.Allure;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Validates a response body against a JSON Schema stored under {@code src/test/resources/schemas}.
 */
public final class SchemaValidator {

    private SchemaValidator() {
    }

    public static void validate(Response response, String classpathSchema) {
        Allure.step("Validate response against schema " + classpathSchema, () -> {
            try (InputStream schema = SchemaValidator.class.getClassLoader()
                    .getResourceAsStream(classpathSchema)) {
                assertThat(schema)
                        .as("Schema file must exist on the classpath: %s", classpathSchema)
                        .isNotNull();
                response.then().body(JsonSchemaValidator.matchesJsonSchema(schema));
            } catch (java.io.IOException e) {
                throw new IllegalStateException("Unable to read schema " + classpathSchema, e);
            }
        });
    }
}
