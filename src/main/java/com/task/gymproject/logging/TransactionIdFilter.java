package com.task.gymproject.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@Order(1)
public class TransactionIdFilter extends OncePerRequestFilter {

    private static final String TRANSACTION_ID = "transactionId";

    @Override
    protected void doFilterInternal(final @NonNull HttpServletRequest request,
                                    final @NonNull HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {
        final var transactionId = UUID.randomUUID().toString();
        MDC.put(TRANSACTION_ID, transactionId);
        request.setAttribute(TRANSACTION_ID, transactionId);
        response.setHeader("X-Transaction-Id", transactionId);
        try {
            log.info("Transaction started. TransactionId: {}", transactionId);
            filterChain.doFilter(request, response);

        } finally {
            log.info("Transaction completed. TransactionId: {}", transactionId);
            MDC.remove(TRANSACTION_ID);
        }
    }
}
