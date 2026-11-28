package com.dikahadir.api.filters;

import com.dikahadir.api.utils.SensitiveDataMasker;
import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Header;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Captures every HTTP exchange as an Allure attachment.
 *
 * <p>Credentials, session cookies and base64 selfies are masked before the payload is
 * attached so that reports can be shared safely.</p>
 */
public class AllureAttachmentFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        attachRequest(requestSpec);

        Response response;
        try {
            response = ctx.next(requestSpec, responseSpec);
        } catch (RuntimeException e) {
            Allure.addAttachment("HTTP Transport Error", "text/plain", String.valueOf(e), ".txt");
            throw e;
        }

        attachResponse(response);
        return response;
    }

    private void attachRequest(FilterableRequestSpecification requestSpec) {
        StringBuilder builder = new StringBuilder();
        builder.append(requestSpec.getMethod()).append(' ').append(requestSpec.getURI()).append('\n');

        builder.append("\n--- Headers ---\n");
        for (Header header : requestSpec.getHeaders()) {
            builder.append(header.getName())
                    .append(": ")
                    .append(SensitiveDataMasker.maskHeader(header.getName(), header.getValue()))
                    .append('\n');
        }

        Object body = requestSpec.getBody();
        if (body != null) {
            builder.append("\n--- Body ---\n");
            String raw = body instanceof String text ? text : String.valueOf(body);
            builder.append(SensitiveDataMasker.maskBody(raw));
        }

        Allure.addAttachment("HTTP Request", "text/plain",
                SensitiveDataMasker.maskUrl(builder.toString()), ".txt");
    }

    private void attachResponse(Response response) {
        StringBuilder builder = new StringBuilder();
        builder.append("HTTP ").append(response.statusCode())
                .append(' ').append(response.getStatusLine()).append('\n');

        builder.append("\n--- Headers ---\n");
        for (Header header : response.getHeaders()) {
            builder.append(header.getName())
                    .append(": ")
                    .append(SensitiveDataMasker.maskHeader(header.getName(), header.getValue()))
                    .append('\n');
        }

        builder.append("\n--- Body ---\n");
        builder.append(renderBody(response));

        Allure.addAttachment("HTTP Response", "text/plain", builder.toString(), ".txt");
    }

    private String renderBody(Response response) {
        byte[] bytes = response.getBody().asByteArray();
        if (bytes == null || bytes.length == 0) {
            return "<empty body>";
        }
        String contentType = response.contentType();
        boolean textual = contentType != null
                && (contentType.contains("json") || contentType.contains("text")
                || contentType.contains("xml") || contentType.contains("csv"));

        if (!textual) {
            return "<binary payload: " + bytes.length + " bytes, content-type=" + contentType + ">";
        }
        return SensitiveDataMasker.maskBody(response.getBody().asString());
    }
}
