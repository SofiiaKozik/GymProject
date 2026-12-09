
package com.task.gymproject.exeption;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Mock
    private HttpServletRequest request;

    private void mockRequest() {
        when(request.getAttribute("transactionId")).thenReturn("transaction-123");
        when(request.getRequestURI()).thenReturn("/api/trainee/profile");
    }

    @Test
    void shouldHandleNotFound() {
        final var exception = mock(EntityNotFoundException.class);
        when(exception.getMessage()).thenReturn("Trainee not found");
        mockRequest();
        final var response = globalExceptionHandler.handleNotFound(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleBadRequest() {
        final var exception = new IllegalArgumentException("Invalid argument");
        mockRequest();
        final var response = globalExceptionHandler.handleBadRequest(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleValidation() {
        final var exception = mock(MethodArgumentNotValidException.class);
        final var bindingResult = mock(BindingResult.class);
        final var fieldError = new FieldError("request", "username", "must not be blank");
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));
        mockRequest();
        final var response = globalExceptionHandler.handleValidation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleBadCredentials() {
        final var exception = new BadCredentialsException("Invalid credentials");
        mockRequest();
        final var response = globalExceptionHandler.handleBadCredentials(exception, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleAccessDenied() {
        final var exception = new AccessDeniedException("Access denied");
        mockRequest();
        final var response = globalExceptionHandler.handleAccessDenied(exception, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleUnexpectedException() {
        final var exception = new RuntimeException("Unexpected error");
        mockRequest();
        final var response = globalExceptionHandler.handleUnexpected(exception, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleInvalidJson() {
        final var exception = mock(HttpMessageNotReadableException.class);
        mockRequest();
        final var response = globalExceptionHandler.handleInvalidJson(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleDataIntegrityViolation() {
        final var exception = new DataIntegrityViolationException("Duplicate username");
        mockRequest();
        final var response = globalExceptionHandler.handleDataIntegrity(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleConstraintViolation() {
        final var exception = new ConstraintViolationException("Invalid value", null);
        mockRequest();
        final var response = globalExceptionHandler.handleConstraintViolation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleMethodNotSupported() {
        final var exception = new HttpRequestMethodNotSupportedException("POST");
        mockRequest();
        final var response = globalExceptionHandler.handleMethodNotSupported(exception, request);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleResourceNotFound() {
        final var exception = mock(NoResourceFoundException.class);
        mockRequest();
        final var response = globalExceptionHandler.handleResourceNotFound(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldHandleUnsupportedMediaType() {
        final var exception = mock(HttpMediaTypeNotSupportedException.class);
        mockRequest();
        final var response = globalExceptionHandler.handleUnsupportedMediaType(exception, request);

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}
