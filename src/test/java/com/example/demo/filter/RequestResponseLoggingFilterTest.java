package com.example.demo.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RequestResponseLoggingFilter Tests")
class RequestResponseLoggingFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private Logger logger;

    @InjectMocks
    private RequestResponseLoggingFilter filter;

    @BeforeEach
    void setUp() {
        // Inject mock logger using reflection
        ReflectionTestUtils.setField(filter, "log", logger);
    }

    @Test
    @DisplayName("Should log request and response for valid path")
    void shouldLogRequestAndResponseForValidPath() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/products");
        when(request.getMethod()).thenReturn("GET");
        when(response.getStatus()).thenReturn(200);
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verify(logger).info(contains("IN: GET /api/products"));
        verify(logger).info(contains("OUT: GET /api/products -> 200"));
    }

    @Test
    @DisplayName("Should skip logging for static resources")
    void shouldSkipLoggingForStaticResources() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/css/style.css");
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verify(logger, never()).info(anyString());
    }

    @Test
    @DisplayName("Should skip logging for actuator endpoints")
    void shouldSkipLoggingForActuatorEndpoints() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/actuator/health");
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verify(logger, never()).info(anyString());
    }

    @Test
    @DisplayName("Should skip logging for favicon")
    void shouldSkipLoggingForFavicon() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/favicon.ico");
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verify(logger, never()).info(anyString());
    }

    @Test
    @DisplayName("Should log different HTTP methods correctly")
    void shouldLogDifferentHttpMethodsCorrectly() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/products");
        when(request.getMethod()).thenReturn("POST");
        when(response.getStatus()).thenReturn(201);
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(logger).info(contains("IN: POST /api/products"));
        verify(logger).info(contains("OUT: POST /api/products -> 201"));
    }

    @Test
    @DisplayName("Should log error status codes correctly")
    void shouldLogErrorStatusCodesCorrectly() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/products/999");
        when(request.getMethod()).thenReturn("GET");
        when(response.getStatus()).thenReturn(404);
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(logger).info(contains("IN: GET /api/products/999"));
        verify(logger).info(contains("OUT: GET /api/products/999 -> 404"));
    }

    @Test
    @DisplayName("Should handle filter chain exceptions and still log")
    void shouldHandleFilterChainExceptionsAndStillLog() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/products");
        when(request.getMethod()).thenReturn("GET");
        when(response.getStatus()).thenReturn(500);
        doThrow(new RuntimeException("Test exception")).when(filterChain).doFilter(request, response);

        // When & Then
        assertThrows(RuntimeException.class, () -> filter.doFilterInternal(request, response, filterChain));

        // Verify logging still occurred despite exception
        verify(logger).info(contains("IN: GET /api/products"));
        verify(logger).info(contains("OUT: GET /api/products -> 500"));
    }

    @Test
    @DisplayName("Should handle query parameters in URI correctly")
    void shouldHandleQueryParametersInURICorrectly() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/products/search?name=test&category=electronics");
        when(request.getMethod()).thenReturn("GET");
        when(response.getStatus()).thenReturn(200);
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(logger).info(contains("IN: GET /api/products/search"));
        verify(logger).info(contains("OUT: GET /api/products/search -> 200"));
    }

    @Test
    @DisplayName("Should log processing time")
    void shouldLogProcessingTime() throws ServletException, IOException, InterruptedException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/products");
        when(request.getMethod()).thenReturn("GET");
        when(response.getStatus()).thenReturn(200);
        doAnswer(invocation -> {
            Thread.sleep(50); // Simulate processing time
            return null;
        }).when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(logger).info(contains("IN: GET /api/products"));
        verify(logger).info(contains("OUT: GET /api/products -> 200"));
        verify(logger).info(matches(".*\\(\\d+ms\\)"));
    }

    @Test
    @DisplayName("Should handle PUT method correctly")
    void shouldHandlePutMethodCorrectly() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/products/1");
        when(request.getMethod()).thenReturn("PUT");
        when(response.getStatus()).thenReturn(200);
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(logger).info(contains("IN: PUT /api/products/1"));
        verify(logger).info(contains("OUT: PUT /api/products/1 -> 200"));
    }

    @Test
    @DisplayName("Should handle DELETE method correctly")
    void shouldHandleDeleteMethodCorrectly() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/products/1");
        when(request.getMethod()).thenReturn("DELETE");
        when(response.getStatus()).thenReturn(204);
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(logger).info(contains("IN: DELETE /api/products/1"));
        verify(logger).info(contains("OUT: DELETE /api/products/1 -> 204"));
    }

    @Test
    @DisplayName("Should handle nested paths correctly")
    void shouldHandleNestedPathsCorrectly() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/v1/products/category/electronics");
        when(request.getMethod()).thenReturn("GET");
        when(response.getStatus()).thenReturn(200);
        doNothing().when(filterChain).doFilter(request, response);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(logger).info(contains("IN: GET /api/v1/products/category/electronics"));
        verify(logger).info(contains("OUT: GET /api/v1/products/category/electronics -> 200"));
    }
}
