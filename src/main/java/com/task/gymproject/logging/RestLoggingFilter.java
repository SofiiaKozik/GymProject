package com.task.gymproject.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;


import java.io.IOException;
import java.nio.charset.Charset;

@Slf4j
@Component
@Order(2)
public class RestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(final @NonNull HttpServletRequest request,
                                    final @NonNull HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {

        final var wrappedRequest = new ContentCachingRequestWrapper(request, 1024 * 1024);
        final var wrappedResponse = new ContentCachingResponseWrapper(response);
        final var startTime = System.currentTimeMillis();
        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            final var duration = System.currentTimeMillis() - startTime;
            final var requestBody = getRequestBody(wrappedRequest);
            final var responseBody = getResponseBody(wrappedResponse);
            log.info("REST Request: method={}, endpoint={}, request={}, status={}, response={}, duration={}ms",
                    request.getMethod(),
                    request.getRequestURI(),
                    sanitize(requestBody),
                    wrappedResponse.getStatus(),
                    sanitize(responseBody),
                    duration);
            wrappedResponse.copyBodyToResponse();
        }
    }

    private String getRequestBody(final @NonNull ContentCachingRequestWrapper request) {
        return new String(request.getContentAsByteArray(), getCharset(request.getCharacterEncoding()));
    }

    private String getResponseBody(final @NonNull ContentCachingResponseWrapper response) {
        return new String(response.getContentAsByteArray(), getCharset(response.getCharacterEncoding()));
    }

    private Charset getCharset(final @NonNull String encoding) {
        return Charset.forName(encoding);
    }


    private String sanitize(final @NonNull String body) {
        if (body.isBlank()) {
            return "No body";
        }

        return body.replaceAll("(?i)(\"(?:password|newPassword|oldPassword|token|accessToken|refreshToken|jwt|access_token|refresh_token)\"\\s*:\\s*\")[^\"]*(\")",
                "$1***$2");
    }

}
