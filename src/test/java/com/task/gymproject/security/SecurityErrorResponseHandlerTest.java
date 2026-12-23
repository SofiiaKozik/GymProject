
package com.task.gymproject.security;

import com.task.gymproject.response.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.ObjectMapper;

import java.io.OutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class SecurityErrorResponseHandlerTest {

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private SecurityErrorResponseHandler securityErrorResponseHandler;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/auth/login");
        response = new MockHttpServletResponse();
    }

    @Test
    void shouldReturnUnauthorizedWhenAuthenticationIsRequired() throws Exception {
        final var exception = new BadCredentialsException("Invalid credentials");

        securityErrorResponseHandler.commence(request, response, exception);

        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
        assertEquals("application/json", response.getContentType().split(";")[0]);
        assertEquals("UTF-8", response.getCharacterEncoding());

        verify(objectMapper).writeValue(any(OutputStream.class), any(ErrorResponse.class));
    }

    @Test
    void shouldReturnForbiddenWhenAccessIsDenied() throws Exception {
        final var exception = new AccessDeniedException("Access denied");

        securityErrorResponseHandler.handle(request, response, exception);

        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());
        assertEquals("application/json", response.getContentType().split(";")[0]);
        assertEquals("UTF-8", response.getCharacterEncoding());

        verify(objectMapper).writeValue(any(OutputStream.class), any(ErrorResponse.class));
    }

    @Test
    void shouldIncludeTransactionIdInErrorResponse() throws Exception {
        final var transactionId = "transaction-123";
        request.setAttribute("transactionId", transactionId);
        final var exception = new BadCredentialsException("Invalid credentials");
        final var captor = ArgumentCaptor.forClass(ErrorResponse.class);

        securityErrorResponseHandler.commence(request, response, exception);

        verify(objectMapper).writeValue(any(OutputStream.class), captor.capture());

        assertEquals(transactionId, captor.getValue().getTransactionId());
    }
}
