package com.dikahadir.api.filters;

import com.dikahadir.api.utils.SensitiveDataMasker;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Console/SLF4J logging with sensitive data masking.
 *
 * <p>Successful exchanges are logged at DEBUG, failures are logged at WARN so that a
 * default CI run stays readable.</p>
 */
public class ApiLoggingFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        long startedAt = System.currentTimeMillis();
        Response response = ctx.next(requestSpec, responseSpec);
        long duration = System.currentTimeMillis() - startedAt;

        String summary = requestSpec.getMethod() + " " + SensitiveDataMasker.maskUrl(requestSpec.getURI())
                + " -> " + response.statusCode() + " (" + duration + " ms)";

        if (response.statusCode() >= 400) {
            LOG.warn("{} | response={}", summary, SensitiveDataMasker.maskBody(response.getBody().asString()));
        } else if (LOG.isDebugEnabled()) {
            LOG.debug("{}", summary);
        }
        return response;
    }
}
