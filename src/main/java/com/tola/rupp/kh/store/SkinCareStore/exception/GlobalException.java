package com.tola.rupp.kh.store.SkinCareStore.exception;

import com.tola.rupp.kh.store.SkinCareStore.data.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalException {

    // ---- Malformed request body / bad JSON ----
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse<Void>> handleInvalidJson(HttpMessageNotReadableException ex) {
        String message = "Invalid request body.";
        if (ex.getMessage() != null && ex.getMessage().contains("UUID")) {
            message = "Invalid UUID format. Please provide a valid UUID.";
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.error(HttpStatus.BAD_REQUEST, message));
    }

    // ---- Bean validation (@Valid on request DTOs) ----
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Invalid value",
                        (existing, replacement) -> existing
                ));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.error(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors));
    }

    // ---- Your own domain exceptions: TooManyAttempts, DuplicateResource, ResourceNotFound, BadRequest, etc. ----
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse<Void>> handleBaseException(BaseException ex) {
        log.warn("Handled [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return ResponseEntity.status(ex.getStatus())
                .body(ErrorResponse.error(ex.getStatus(), ex.getMessage()));
    }

    // ---- Spring Security ----
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.error(HttpStatus.UNAUTHORIZED, "Invalid phone number or password."));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse<Void>> handleDisabled(DisabledException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.error(HttpStatus.FORBIDDEN, ex.getMessage()));
    }

    // ---- Database constraint violations ----
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        String message = "Duplicate entry — this record already exists.";
        if (ex.getMessage() != null && ex.getMessage().contains("uq_product_supplier")) {
            message = "This product already exists for the given supplier.";
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.error(HttpStatus.CONFLICT, message));
    }

    // ---- Async timeouts ----
    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public ResponseEntity<ErrorResponse<Void>> handleAsyncTimeout(AsyncRequestTimeoutException ex) {
        log.warn("Async request timed out", ex);
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(ErrorResponse.error(HttpStatus.GATEWAY_TIMEOUT, "Request took too long. Please try again."));
    }

    // ---- Explicit ResponseStatusException thrown anywhere in the app ----
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse<Void>> handleResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        log.warn("Handled ResponseStatusException: {} - {}", status, ex.getReason());
        return ResponseEntity.status(status)
                .body(ErrorResponse.error(status, ex.getReason() != null ? ex.getReason() : status.getReasonPhrase()));
    }

    // ---- Bad UUIDs / bad arguments (e.g. UUID.fromString failures, invalid method args) ----
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse<Void>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.error(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // ---- Conflicting state, e.g. duplicate helpful-vote ----
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse<Void>> handleIllegalState(IllegalStateException ex) {
        log.warn("Illegal state: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.error(HttpStatus.CONFLICT, ex.getMessage()));
    }

    // ---- Null principal / missing auth context ----
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponse<Void>> handleNullPointer(NullPointerException ex) {
        log.error("Unexpected null reference", ex);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.error(HttpStatus.UNAUTHORIZED, "Missing or invalid authentication context."));
    }

    // ---- Fallback: anything unhandled ----
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse<Void>> handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again later."));
    }
}