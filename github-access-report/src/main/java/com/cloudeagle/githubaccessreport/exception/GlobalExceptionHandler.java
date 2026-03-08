package com.cloudeagle.githubaccessreport.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<Map<String, Object>> handleWebClientException(WebClientResponseException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", ex.getStatusCode().value());
        
        if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
            body.put("error", "Unauthorized: Please check your GitHub Personal Access Token.");
        } else if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
            body.put("error", "Not Found: The organization or repository could not be found. Check if the bot has access.");
        } else if (ex.getStatusCode() == HttpStatus.FORBIDDEN) {
            String rateLimitRemaining = ex.getHeaders() != null ? ex.getHeaders().getFirst("X-RateLimit-Remaining") : null;
            if ("0".equals(rateLimitRemaining)) {
                body.put("error", "GitHub API Error: Rate limit exceeded. Please configure a valid GitHub token.");
            } else {
                body.put("error", "GitHub API Error: Forbidden. You may not have push access to the repository. Details: " + ex.getResponseBodyAsString());
            }
        } else {
            body.put("error", "GitHub API Error: " + ex.getStatusText() + " - " + ex.getResponseBodyAsString());
        }
        
        return new ResponseEntity<>(body, ex.getStatusCode());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("error", "An unexpected error occurred: " + ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
