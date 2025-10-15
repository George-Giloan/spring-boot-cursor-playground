package com.example.demo.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ErrorResponse Tests")
class ErrorResponseTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Should create ErrorResponse with builder pattern")
    void shouldCreateErrorResponseWithBuilderPattern() {
        // Given
        LocalDateTime timestamp = LocalDateTime.now();
        Map<String, String> validationErrors = new HashMap<>();
        validationErrors.put("name", "Name is required");
        validationErrors.put("email", "Email is invalid");

        // When
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(timestamp)
                .status(400)
                .error("Bad Request")
                .message("Validation failed")
                .path("/api/test")
                .validationErrors(validationErrors)
                .build();

        // Then
        assertNotNull(errorResponse);
        assertEquals(timestamp, errorResponse.getTimestamp());
        assertEquals(400, errorResponse.getStatus());
        assertEquals("Bad Request", errorResponse.getError());
        assertEquals("Validation failed", errorResponse.getMessage());
        assertEquals("/api/test", errorResponse.getPath());
        assertNotNull(errorResponse.getValidationErrors());
        assertEquals(2, errorResponse.getValidationErrors().size());
        assertEquals("Name is required", errorResponse.getValidationErrors().get("name"));
        assertEquals("Email is invalid", errorResponse.getValidationErrors().get("email"));
    }

    @Test
    @DisplayName("Should create minimal ErrorResponse")
    void shouldCreateMinimalErrorResponse() {
        // Given & When
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(500)
                .error("Internal Server Error")
                .message("An unexpected error occurred")
                .path("/api/test")
                .build();

        // Then
        assertNotNull(errorResponse);
        assertNotNull(errorResponse.getTimestamp());
        assertEquals(500, errorResponse.getStatus());
        assertEquals("Internal Server Error", errorResponse.getError());
        assertEquals("An unexpected error occurred", errorResponse.getMessage());
        assertEquals("/api/test", errorResponse.getPath());
        assertNull(errorResponse.getValidationErrors());
    }

    @Test
    @DisplayName("Should serialize to JSON correctly")
    void shouldSerializeToJsonCorrectly() throws Exception {
        // Given
        LocalDateTime timestamp = LocalDateTime.of(2023, 12, 25, 10, 30, 45);
        Map<String, String> validationErrors = new HashMap<>();
        validationErrors.put("field", "Error message");

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(timestamp)
                .status(400)
                .error("Bad Request")
                .message("Validation failed")
                .path("/api/test")
                .validationErrors(validationErrors)
                .build();

        // When
        String json = objectMapper.writeValueAsString(errorResponse);

        // Then
        assertNotNull(json);
        assertTrue(json.contains("\"status\":400"));
        assertTrue(json.contains("\"error\":\"Bad Request\""));
        assertTrue(json.contains("\"message\":\"Validation failed\""));
        assertTrue(json.contains("\"path\":\"/api/test\""));
        assertTrue(json.contains("\"field\":\"Error message\""));
        assertTrue(json.contains("2023-12-25T10:30:45"));
    }

    @Test
    @DisplayName("Should deserialize from JSON correctly")
    void shouldDeserializeFromJsonCorrectly() throws Exception {
        // Given
        String json = """
            {
                "timestamp": "2023-12-25T10:30:45.123",
                "status": 404,
                "error": "Not Found",
                "message": "Resource not found",
                "path": "/api/products/999",
                "validationErrors": {
                    "id": "Invalid ID format"
                }
            }
            """;

        // When
        ErrorResponse errorResponse = objectMapper.readValue(json, ErrorResponse.class);

        // Then
        assertNotNull(errorResponse);
        assertNotNull(errorResponse.getTimestamp());
        assertEquals(404, errorResponse.getStatus());
        assertEquals("Not Found", errorResponse.getError());
        assertEquals("Resource not found", errorResponse.getMessage());
        assertEquals("/api/products/999", errorResponse.getPath());
        assertNotNull(errorResponse.getValidationErrors());
        assertEquals("Invalid ID format", errorResponse.getValidationErrors().get("id"));
    }

    @Test
    @DisplayName("Should handle null validation errors")
    void shouldHandleNullValidationErrors() {
        // Given & When
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(500)
                .error("Internal Server Error")
                .message("An error occurred")
                .path("/api/test")
                .validationErrors(null)
                .build();

        // Then
        assertNotNull(errorResponse);
        assertNull(errorResponse.getValidationErrors());
    }

    @Test
    @DisplayName("Should handle empty validation errors")
    void shouldHandleEmptyValidationErrors() {
        // Given & When
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(400)
                .error("Bad Request")
                .message("Validation failed")
                .path("/api/test")
                .validationErrors(new HashMap<>())
                .build();

        // Then
        assertNotNull(errorResponse);
        assertNotNull(errorResponse.getValidationErrors());
        assertTrue(errorResponse.getValidationErrors().isEmpty());
    }
}
