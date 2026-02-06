package com.salessavvy.exception;

import com.salessavvy.constants.AppConstants;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global Exception Handler
 * Handles all exceptions thrown by the application and returns standardized error responses
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles validation errors from @Valid annotations
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ApiResponses(value = {
        @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        log.warn("Validation error for request {}: {}", req.getRequestURI(), ex.getMessage());
        
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fields.put(fe.getField(), fe.getDefaultMessage());
        }
        
        ApiError err = createApiError(HttpStatus.BAD_REQUEST, AppConstants.ERROR_VALIDATION_FAILED, req.getRequestURI());
        err.setFieldErrors(fields);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    /**
     * Handles resource not found exceptions
     */
    @ExceptionHandler(NotFoundException.class)
    @ApiResponses(value = {
        @ApiResponse(responseCode = "404", description = "Resource not found")
    })
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex, HttpServletRequest req) {
        log.warn("Resource not found for request {}: {}", req.getRequestURI(), ex.getMessage());
        ApiError err = createApiError(HttpStatus.NOT_FOUND, ex.getMessage(), req.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
    }

    /**
     * Handles bad request exceptions
     */
    @ExceptionHandler(BadRequestException.class)
    @ApiResponses(value = {
        @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, HttpServletRequest req) {
        log.warn("Bad request for {}: {}", req.getRequestURI(), ex.getMessage());
        ApiError err = createApiError(HttpStatus.BAD_REQUEST, ex.getMessage(), req.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    /**
     * Handles unauthorized access exceptions
     */
    @ExceptionHandler(UnauthorizedException.class)
    @ApiResponses(value = {
        @ApiResponse(responseCode = "401", description = "Unauthorized access")
    })
    public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException ex, HttpServletRequest req) {
        log.warn("Unauthorized access attempt for {}: {}", req.getRequestURI(), ex.getMessage());
        ApiError err = createApiError(HttpStatus.UNAUTHORIZED, ex.getMessage(), req.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
    }

    /**
     * Handles all other exceptions
     */
    @ExceptionHandler(Exception.class)
    @ApiResponses(value = {
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error for request {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        ApiError err = createApiError(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
    }

    /**
     * Creates a standardized API error response
     */
    private ApiError createApiError(HttpStatus status, String message, String path) {
        ApiError err = new ApiError();
        err.setTimestamp(LocalDateTime.now());
        err.setStatus(status.value());
        err.setError(status.getReasonPhrase());
        err.setMessage(message);
        err.setPath(path);
        return err;
    }
}

