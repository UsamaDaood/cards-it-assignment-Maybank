package com.maybank.cardsit.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Requirement #4: every API call has its REQUEST and RESPONSE info logged
 * to a dedicated log file (see logback-spring.xml -> logs/request-response.log).
 *
 * Uses Content-Caching wrappers so the request/response body can be read
 * for logging without consuming the stream for the rest of the app.
 */
@Component
@Order(1)
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestResponseLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        String uri = request.getRequestURI();
        if (uri.contains("swagger") || uri.contains("api-docs") || uri.contains("/v3/api-docs")) {
            filterChain.doFilter(request, response);
            return;
        }

        String traceId = UUID.randomUUID().toString().substring(0, 8);
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            String requestBody = getContentAsString(wrappedRequest.getContentAsByteArray());
            String responseBody = getContentAsString(wrappedResponse.getContentAsByteArray());

            log.info("[{}] >>> REQUEST  | {} {} | Query: {} | Content-Type: {} | Body: {}",
                    traceId,
                    wrappedRequest.getMethod(),
                    wrappedRequest.getRequestURI(),
                    wrappedRequest.getQueryString(),
                    wrappedRequest.getContentType(),
                    requestBody);

            log.info("[{}] <<< RESPONSE | Status: {} | Duration: {}ms | Body: {}",
                    traceId,
                    wrappedResponse.getStatus(),
                    duration,
                    responseBody);

            // Must copy the cached body back into the real response, or the client gets nothing.
            wrappedResponse.copyBodyToResponse();
        }
    }

    private String getContentAsString(byte[] content) {
        if (content == null || content.length == 0) {
            return "";
        }
        String body = new String(content, StandardCharsets.UTF_8);
        return body.length() > 2000 ? body.substring(0, 2000) + "...[truncated]" : body;
    }
}
