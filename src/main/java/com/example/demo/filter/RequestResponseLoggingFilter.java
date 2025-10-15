package com.example.demo.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

@Component
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestResponseLoggingFilter.class);
    private static final AntPathMatcher pathMatcher = new AntPathMatcher();

    // Exclude static resources and actuator endpoints from logging
    private static final String[] EXCLUDE_PATHS = {
        "/css/**", "/js/**", "/images/**", "/favicon.ico",
        "/actuator/**", "/error"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        
        // Skip logging for excluded paths
        if (shouldSkipLogging(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        String method = request.getMethod();
        String path = UriComponentsBuilder.fromUriString(requestPath).build().getPath();
        Instant startTime = Instant.now();

        try {
            // Continue with the filter chain
            filterChain.doFilter(request, response);
        } finally {
            // Log both request and response after processing (only once)
            Duration duration = Duration.between(startTime, Instant.now());
            int status = response.getStatus();
            log.info("IN: {} {}\nOUT: {} {} -> {} ({}ms)", method, path, method, path, status, duration.toMillis());
        }
    }

    private boolean shouldSkipLogging(String requestPath) {
        for (String pattern : EXCLUDE_PATHS) {
            if (pathMatcher.match(pattern, requestPath)) {
                return true;
            }
        }
        return false;
    }
}
