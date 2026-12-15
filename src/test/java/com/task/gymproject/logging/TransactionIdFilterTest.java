
package com.task.gymproject.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionIdFilterTest {

    @InjectMocks
    private TransactionIdFilter transactionIdFilter;

    @Mock
    private FilterChain filterChain;

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void shouldGenerateTransactionIdAndAddItToRequestAndResponse() throws ServletException, IOException {
        final var request = new MockHttpServletRequest();
        final var response = new MockHttpServletResponse();
        transactionIdFilter.doFilterInternal(request, response, filterChain);
        final var transactionId = (String) request.getAttribute("transactionId");

        assertNotNull(transactionId);
        assertDoesNotThrow(() -> UUID.fromString(transactionId));
        assertEquals(transactionId, response.getHeader("X-Transaction-Id"));
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldRemoveTransactionIdFromMdcAfterRequest() throws ServletException, IOException {
        final var request = new MockHttpServletRequest();
        final var response = new MockHttpServletResponse();

        transactionIdFilter.doFilterInternal(request, response, filterChain);
        assertNull(MDC.get("transactionId"));
    }

    @Test
    void shouldRemoveTransactionIdFromMdcWhenExceptionOccurs() throws ServletException, IOException {
        final var request = new MockHttpServletRequest();
        final var response = new MockHttpServletResponse();

        doThrow(new ServletException("Request processing failed")).when(filterChain).doFilter(request, response);
        assertThrows(ServletException.class, () -> transactionIdFilter.doFilterInternal(request, response, filterChain));
        assertNull(MDC.get("transactionId"));
        assertNotNull(request.getAttribute("transactionId"));
        assertEquals(request.getAttribute("transactionId"), response.getHeader("X-Transaction-Id"));
    }

    @Test
    void shouldPropagateIOExceptionAndRemoveTransactionIdFromMdc() throws ServletException, IOException {
        final var request = new MockHttpServletRequest();
        final var response = new MockHttpServletResponse();

        doThrow(new IOException("Request processing failed")).when(filterChain).doFilter(request, response);
        assertThrows(IOException.class, () -> transactionIdFilter.doFilterInternal(request, response, filterChain));
        assertNull(MDC.get("transactionId"));
    }
}
