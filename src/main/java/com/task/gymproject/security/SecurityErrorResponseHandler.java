
package com.task.gymproject.security;

import tools.jackson.databind.ObjectMapper;
import com.task.gymproject.response.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityErrorResponseHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(final HttpServletRequest request,
                         final HttpServletResponse response,
                         final AuthenticationException exception) throws IOException, ServletException {

        writeErrorResponse(request, response, HttpStatus.UNAUTHORIZED, "Authentication is required");
    }

    @Override
    public void handle(final HttpServletRequest request,
                       final HttpServletResponse response,
                       final org.springframework.security.access.AccessDeniedException exception) throws IOException {

        writeErrorResponse(request, response, HttpStatus.FORBIDDEN, "Access denied");
    }

    private void writeErrorResponse(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final HttpStatus status,
                                    final String message) throws IOException {

        final var transactionId = (String) request.getAttribute("transactionId");
        final var errorResponse = new ErrorResponse(LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                transactionId);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), errorResponse);

        log.warn("Security request rejected. Status: {}, Message: {}, Path: {}, TransactionId: {}",
                status.value(),
                message,
                request.getRequestURI(),
                transactionId);
    }
}
