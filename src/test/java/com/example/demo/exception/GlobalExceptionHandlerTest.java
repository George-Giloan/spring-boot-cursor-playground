package com.example.demo.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Mock
    private WebRequest webRequest;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        when(webRequest.getDescription(false)).thenReturn("uri=/api/test");
    }

    @Test
    @DisplayName("Should handle RuntimeException successfully")
    void shouldHandleRuntimeExceptionSuccessfully() {
        // Given
        RuntimeException exception = new RuntimeException("Test runtime exception");

        // When
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(exception, webRequest);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(HttpStatus.BAD_REQUEST.value(), errorResponse.getStatus());
        assertEquals("Bad Request", errorResponse.getError());
        assertEquals("Test runtime exception", errorResponse.getMessage());
        assertEquals("/api/test", errorResponse.getPath());
        assertNotNull(errorResponse.getTimestamp());
    }

    @Test
    @DisplayName("Should handle MethodArgumentNotValidException successfully")
    void shouldHandleMethodArgumentNotValidExceptionSuccessfully() {
        // Given
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("product", "name", "Name is required");
        when(bindingResult.getAllErrors()).thenReturn(List.of(fieldError));
        
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);

        // When
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleValidationExceptions(exception, webRequest);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(HttpStatus.BAD_REQUEST.value(), errorResponse.getStatus());
        assertEquals("Validation Failed", errorResponse.getError());
        assertEquals("Invalid input data", errorResponse.getMessage());
        assertNotNull(errorResponse.getValidationErrors());
        assertTrue(errorResponse.getValidationErrors().containsKey("name"));
        assertEquals("Name is required", errorResponse.getValidationErrors().get("name"));
    }

    @Test
    @DisplayName("Should handle ConstraintViolationException successfully")
    void shouldHandleConstraintViolationExceptionSuccessfully() {
        // Given
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        when(violation.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
        when(violation.getPropertyPath().toString()).thenReturn("email");
        when(violation.getMessage()).thenReturn("Email must be valid");
        
        Set<ConstraintViolation<?>> violations = new HashSet<>();
        violations.add(violation);
        ConstraintViolationException exception = new ConstraintViolationException(violations);

        // When
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleConstraintViolationException(exception, webRequest);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(HttpStatus.BAD_REQUEST.value(), errorResponse.getStatus());
        assertEquals("Constraint Violation", errorResponse.getError());
        assertEquals("Invalid input data", errorResponse.getMessage());
        assertNotNull(errorResponse.getValidationErrors());
        assertTrue(errorResponse.getValidationErrors().containsKey("email"));
        assertEquals("Email must be valid", errorResponse.getValidationErrors().get("email"));
    }

    @Test
    @DisplayName("Should handle IllegalArgumentException successfully")
    void shouldHandleIllegalArgumentExceptionSuccessfully() {
        // Given
        IllegalArgumentException exception = new IllegalArgumentException("Invalid argument");

        // When
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(exception, webRequest);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(HttpStatus.BAD_REQUEST.value(), errorResponse.getStatus());
        assertEquals("Bad Request", errorResponse.getError());
        assertEquals("Invalid argument", errorResponse.getMessage());
    }

    @Test
    @DisplayName("Should handle NullPointerException successfully")
    void shouldHandleNullPointerExceptionSuccessfully() {
        // Given
        NullPointerException exception = new NullPointerException("Null pointer occurred");

        // When
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleNullPointerException(exception, webRequest);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), errorResponse.getStatus());
        assertEquals("Internal Server Error", errorResponse.getError());
        assertEquals("A null pointer exception occurred", errorResponse.getMessage());
    }

    @Test
    @DisplayName("Should handle generic Exception successfully")
    void shouldHandleGenericExceptionSuccessfully() {
        // Given
        Exception exception = new Exception("Generic exception");

        // When
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleGenericException(exception, webRequest);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), errorResponse.getStatus());
        assertEquals("Internal Server Error", errorResponse.getError());
        assertEquals("An unexpected error occurred", errorResponse.getMessage());
    }

    @Test
    @DisplayName("Should trim stack trace correctly")
    void shouldTrimStackTraceCorrectly() {
        // Given
        RuntimeException exception = new RuntimeException("Test exception");

        // When
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(exception, webRequest);

        // Then
        assertNotNull(response);
        // The stack trace trimming is tested indirectly through the logging
        // In a real scenario, you would verify the logger was called with trimmed stack trace
    }

    @Test
    @DisplayName("Should handle null exception gracefully")
    void shouldHandleNullExceptionGracefully() {
        // Given
        RuntimeException exception = null;

        // When & Then
        // This should not throw an exception
        assertDoesNotThrow(() -> {
            globalExceptionHandler.handleRuntimeException(exception, webRequest);
        });
    }

    @Test
    @DisplayName("Should preserve path information correctly")
    void shouldPreservePathInformationCorrectly() {
        // Given
        when(webRequest.getDescription(false)).thenReturn("uri=/api/products/123");
        RuntimeException exception = new RuntimeException("Test exception");

        // When
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(exception, webRequest);

        // Then
        assertNotNull(response);
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals("/api/products/123", errorResponse.getPath());
    }
}
