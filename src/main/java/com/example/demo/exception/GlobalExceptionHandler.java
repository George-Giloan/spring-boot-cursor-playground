package com.example.demo.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex, WebRequest request) {
        String trimmedStackTrace = trimStackTrace(ex);
        logger.error("Runtime exception occurred: {} - Stack trace: {}", ex.getMessage(), trimmedStackTrace);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        String trimmedStackTrace = trimStackTrace(ex);
        logger.error("Validation exception occurred: {} - Stack trace: {}", ex.getMessage(), trimmedStackTrace);
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Failed")
                .message("Invalid input data")
                .path(request.getDescription(false).replace("uri=", ""))
                .validationErrors(errors)
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException ex, WebRequest request) {
        String trimmedStackTrace = trimStackTrace(ex);
        logger.error("Constraint violation exception occurred: {} - Stack trace: {}", ex.getMessage(), trimmedStackTrace);
        
        Map<String, String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage
                ));

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Constraint Violation")
                .message("Invalid input data")
                .path(request.getDescription(false).replace("uri=", ""))
                .validationErrors(errors)
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        String trimmedStackTrace = trimStackTrace(ex);
        logger.error("Illegal argument exception occurred: {} - Stack trace: {}", ex.getMessage(), trimmedStackTrace);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponse> handleNullPointerException(NullPointerException ex, WebRequest request) {
        String trimmedStackTrace = trimStackTrace(ex);
        logger.error("Null pointer exception occurred: {} - Stack trace: {}", ex.getMessage(), trimmedStackTrace);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Internal Server Error")
                .message("A null pointer exception occurred")
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        String trimmedStackTrace = trimStackTrace(ex);
        logger.error("Unexpected exception occurred: {} - Stack trace: {}", ex.getMessage(), trimmedStackTrace);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Internal Server Error")
                .message("An unexpected error occurred")
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Trims the stack trace to keep only relevant frames for cloud platforms.
     * This strategy is commonly used in Kubernetes environments to reduce log noise
     * and focus on application-specific stack frames.
     */
    private String trimStackTrace(Throwable throwable) {
        if (throwable == null) {
            return "No stack trace available";
        }

        StackTraceElement[] stackTrace = throwable.getStackTrace();
        if (stackTrace == null || stackTrace.length == 0) {
            return "Empty stack trace";
        }

        StringBuilder trimmedTrace = new StringBuilder();
        
        // Keep the first few frames (usually the most relevant)
        int framesToKeep = Math.min(10, stackTrace.length);
        
        // Skip common framework/container frames that are not useful for debugging
        String[] skipPatterns = {
            "org.springframework.boot",
            "org.springframework.web",
            "org.springframework.security",
            "org.apache.catalina",
            "org.apache.tomcat",
            "java.util.concurrent",
            "java.lang.reflect",
            "sun.reflect",
            "jdk.internal.reflect",
            "org.eclipse.jetty",
            "io.undertow",
            "reactor.core",
            "org.hibernate",
            "com.zaxxer.hikari"
        };

        int keptFrames = 0;
        for (int i = 0; i < stackTrace.length && keptFrames < framesToKeep; i++) {
            StackTraceElement frame = stackTrace[i];
            String className = frame.getClassName();
            
            // Skip frames from common framework/container classes
            boolean shouldSkip = false;
            for (String pattern : skipPatterns) {
                if (className.startsWith(pattern)) {
                    shouldSkip = true;
                    break;
                }
            }
            
            if (!shouldSkip || i < 3) { // Always keep first 3 frames for context
                trimmedTrace.append("    at ").append(frame.toString()).append("\n");
                keptFrames++;
            }
        }

        // add the last 3 frames also if the stack trace is more than 10 frames. But if for example the stack trace length is 12, only add the last 2.
        if (stackTrace.length > framesToKeep) {
            for (int i = stackTrace.length - 3; i < stackTrace.length; i++) {
                trimmedTrace.append("    at ").append(stackTrace[i].toString()).append("\n");
            }
        }


        // Add indicator if stack trace was trimmed
        if (stackTrace.length > framesToKeep) {
            trimmedTrace.append("    ... ").append(stackTrace.length - framesToKeep)
                       .append(" more frames trimmed for brevity\n");
        }

        return trimmedTrace.toString().trim();
    }
}
