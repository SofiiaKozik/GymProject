
package com.task.gymproject.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RestLoggingFilterTest {

    @InjectMocks
    private RestLoggingFilter restLoggingFilter;

    @Mock
    private FilterChain filterChain;

    @Test
    void shouldContinueFilterChain() throws ServletException, IOException {
        final var request = new MockHttpServletRequest("POST", "/api/training/add");
        final var response = new MockHttpServletResponse();
        restLoggingFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(any(ContentCachingRequestWrapper.class), any(ContentCachingResponseWrapper.class));
    }

    @Test
    void shouldCopyResponseBodyToOriginalResponse() throws ServletException, IOException {
        final var request = new MockHttpServletRequest("POST", "/api/training/add");
        final var response = new MockHttpServletResponse();
        doAnswer(invocation -> {
            final var wrappedResponse = (ContentCachingResponseWrapper) invocation.getArgument(1);
            wrappedResponse.getWriter().write("Training created");
            wrappedResponse.setStatus(HttpServletResponse.SC_CREATED);
            return null;
        }).when(filterChain).doFilter(any(), any());
        restLoggingFilter.doFilterInternal(request, response, filterChain);

        assertEquals("Training created", response.getContentAsString());
        assertEquals(HttpServletResponse.SC_CREATED, response.getStatus());
    }

    @Test
    void shouldHandleEmptyRequestAndResponseBodies() throws ServletException, IOException {
        final var request = new MockHttpServletRequest("GET", "/api/trainee/profile");
        final var response = new MockHttpServletResponse();
        restLoggingFilter.doFilterInternal(request, response, filterChain);

        assertEquals(200, response.getStatus());
        assertEquals("", response.getContentAsString());
        verify(filterChain).doFilter(any(), any());
    }

    @Test
    void shouldPassWrappedRequestAndResponseToFilterChain() throws ServletException, IOException {
        final var request = new MockHttpServletRequest("GET", "/api/trainer/profile");
        final var response = new MockHttpServletResponse();
        doAnswer(invocation -> {
            final var wrappedRequest = (ContentCachingRequestWrapper) invocation.getArgument(0);
            final var wrappedResponse = (ContentCachingResponseWrapper) invocation.getArgument(1);
            assertEquals("/api/trainer/profile", wrappedRequest.getRequestURI());
            wrappedResponse.setStatus(HttpServletResponse.SC_OK);
            return null;
        }).when(filterChain).doFilter(any(), any());
        restLoggingFilter.doFilterInternal(request, response, filterChain);
        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
    }

    @Test
    void shouldCopyResponseBodyWhenFilterChainThrowsException() throws ServletException, IOException {
        final var request = new MockHttpServletRequest("GET", "/api/trainee/profile");
        final var response = new MockHttpServletResponse();

        doAnswer(invocation -> {
            final var wrappedResponse = (ContentCachingResponseWrapper) invocation.getArgument(1);
            wrappedResponse.getWriter().write("Internal server error");
            throw new ServletException("Request failed");
        }).when(filterChain).doFilter(any(), any());
        assertThrows(ServletException.class, () -> restLoggingFilter.doFilterInternal(request, response, filterChain));
        assertEquals("Internal server error", response.getContentAsString());
    }
}
