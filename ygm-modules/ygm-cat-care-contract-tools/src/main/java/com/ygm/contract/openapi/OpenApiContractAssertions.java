package com.ygm.contract.openapi;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.model.Request;
import com.atlassian.oai.validator.model.SimpleRequest;
import com.atlassian.oai.validator.model.SimpleResponse;
import com.atlassian.oai.validator.report.ValidationReport;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * 使用 Atlassian {@code swagger-request-validator} 对 HTTP 请求/响应与 OpenAPI 3 契约做严格校验。
 */
public final class OpenApiContractAssertions {

    private static final OpenApiInteractionValidator VALIDATOR;

    static {
        try (InputStream in = OpenApiContractAssertions.class.getResourceAsStream("/contracts/openapi-app-cat-care.yaml")) {
            if (in == null) {
                throw new IllegalStateException("classpath:/contracts/openapi-app-cat-care.yaml 缺失");
            }
            String yaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            VALIDATOR = OpenApiInteractionValidator.createForInlineApiSpecification(yaml).build();
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private OpenApiContractAssertions() {
    }

    /**
     * 与 OpenAPI {@code paths} 键一致的路径：优先 {@link HttpServletRequest#getServletPath()}，否则对 {@link HttpServletRequest#getRequestURI()} 去掉 {@link HttpServletRequest#getContextPath()}。
     */
    public static String pathForContract(HttpServletRequest request) {
        String p = request.getServletPath();
        if (p != null && !p.isEmpty()) {
            return p;
        }
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri != null && uri.startsWith(ctx)) {
            return uri.substring(ctx.length());
        }
        return uri;
    }

    /**
     * 仅校验响应体与契约中该路径、方法下的 200 schema。
     *
     * @param path    与契约 paths 键一致的实际路径（如 {@code /orders/1}、{@code /moments/feed}）
     * @param method  HTTP 方法
     * @param status  HTTP 状态码
     * @param rawContentType {@code Content-Type}，可含 charset
     * @param jsonBody 响应体 JSON 字符串
     */
    public static void assertResponseMatchesSpec(String path, Request.Method method, int status,
                                                 String rawContentType, String jsonBody) {
        String ct = normalizeContentType(rawContentType);
        SimpleResponse.Builder b = SimpleResponse.Builder.status(status).withBody(jsonBody == null ? "" : jsonBody);
        if (ct != null) {
            b = b.withContentType(ct);
        }
        assertNoErrors(VALIDATOR.validateResponse(path, method, b.build()));
    }

    /**
     * 校验 POST /orders 的请求与响应（含请求体 schema）。
     */
    public static void assertPostOrdersInteractionMatchesSpec(String requestJson, int status,
                                                                String rawContentType, String responseJson) {
        SimpleRequest req = SimpleRequest.Builder.post("/orders")
            .withContentType("application/json")
            .withBody(requestJson)
            .build();
        String ct = normalizeContentType(rawContentType);
        SimpleResponse.Builder b = SimpleResponse.Builder.status(status).withBody(responseJson == null ? "" : responseJson);
        if (ct != null) {
            b = b.withContentType(ct);
        }
        assertNoErrors(VALIDATOR.validate(req, b.build()));
    }

    /**
     * 校验 POST /cat-score/score 的请求与响应。
     */
    public static void assertPostCatScoreInteractionMatchesSpec(String requestJson, int status,
                                                                String rawContentType, String responseJson) {
        SimpleRequest req = SimpleRequest.Builder.post("/cat-score/score")
            .withContentType("application/json")
            .withBody(requestJson)
            .build();
        String ct = normalizeContentType(rawContentType);
        SimpleResponse.Builder b = SimpleResponse.Builder.status(status).withBody(responseJson == null ? "" : responseJson);
        if (ct != null) {
            b = b.withContentType(ct);
        }
        assertNoErrors(VALIDATOR.validate(req, b.build()));
    }

    /**
     * 校验 POST /orders/{id}/accept 的请求与响应。
     */
    public static void assertPostOrderAcceptInteractionMatchesSpec(long orderId, String requestJson, int status,
                                                                   String rawContentType, String responseJson) {
        SimpleRequest req = SimpleRequest.Builder.post("/orders/" + orderId + "/accept")
            .withContentType("application/json")
            .withBody(requestJson == null ? "" : requestJson)
            .build();
        String ct = normalizeContentType(rawContentType);
        SimpleResponse.Builder b = SimpleResponse.Builder.status(status).withBody(responseJson == null ? "" : responseJson);
        if (ct != null) {
            b = b.withContentType(ct);
        }
        assertNoErrors(VALIDATOR.validate(req, b.build()));
    }

    /**
     * 校验 POST /orders/{id}/complete 的响应（无请求体）。
     */
    public static void assertPostOrderCompleteInteractionMatchesSpec(long orderId, int status,
                                                                      String rawContentType, String responseJson) {
        SimpleRequest req = SimpleRequest.Builder.post("/orders/" + orderId + "/complete").build();
        String ct = normalizeContentType(rawContentType);
        SimpleResponse.Builder b = SimpleResponse.Builder.status(status).withBody(responseJson == null ? "" : responseJson);
        if (ct != null) {
            b = b.withContentType(ct);
        }
        assertNoErrors(VALIDATOR.validate(req, b.build()));
    }

    private static String normalizeContentType(String raw) {
        if (raw == null || raw.isBlank()) {
            return "application/json";
        }
        int semi = raw.indexOf(';');
        return semi > 0 ? raw.substring(0, semi).trim() : raw.trim();
    }

    private static void assertNoErrors(ValidationReport report) {
        if (!report.hasErrors()) {
            return;
        }
        String detail = report.getMessages().stream()
            .map(m -> m.getMessage() + " (" + m.getKey() + ")")
            .collect(Collectors.joining("\n"));
        throw new AssertionError("OpenAPI 契约校验失败:\n" + detail);
    }
}
