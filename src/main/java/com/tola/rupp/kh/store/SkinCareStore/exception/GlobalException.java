package com.tola.rupp.kh.store.SkinCareStore.exception;

import com.tola.rupp.kh.store.SkinCareStore.data.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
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
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalException {

    // 400 - Invalid JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse<Void>> handleInvalidJson(HttpMessageNotReadableException ex) {
        String message = "Invalid request body.";
        if (ex.getMessage() != null && ex.getMessage().contains("UUID")) {
            message = "Invalid UUID format. Please provide a valid UUID.";
        }
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.error(
                        HttpStatus.BAD_REQUEST,
                        message
                ));
    }

    // 400 - Validation
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors =
                ex.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .collect(Collectors.toMap(
                                FieldError::getField,
                                fe -> fe.getDefaultMessage() != null
                                        ? fe.getDefaultMessage()
                                        : "Invalid value",
                                (existing, _) -> existing
                        ));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.error(
                        HttpStatus.BAD_REQUEST,
                        "Validation failed",
                        fieldErrors
                ));
    }

    // 400 - Invalid PathVariable / RequestParam type
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn(
                "Parameter type mismatch: parameter={}, value={}, requiredType={}",
                ex.getName(),
                ex.getValue(),
                ex.getRequiredType()
        );
        String message;
        if ("userId".equals(ex.getName()) && ex.getRequiredType() == UUID.class) {
            message = "Invalid userId. Please provide a valid UUID.";
        } else if (ex.getRequiredType() == UUID.class) {
            message = "Invalid " + ex.getName() + ". Please provide a valid UUID.";
        } else {
            message = "Invalid value for parameter: " + ex.getName();
        }
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.error(
                        HttpStatus.BAD_REQUEST,
                        message
                ));
    }

    // Custom application exceptions
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse<Void>> handleBaseException(BaseException ex) {
        log.warn(
                "Handled [{}]: {}",
                ex.getClass().getSimpleName(),
                ex.getMessage()
        );
        return ResponseEntity
                .status(ex.getStatus())
                .body(ErrorResponse.error(
                        ex.getStatus(),
                        ex.getMessage()
                ));
    }

    // 401 - Bad credentials
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.error(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid phone number or password."
                ));
    }

    // 403 - Disabled
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse<Void>> handleDisabled(DisabledException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.error(
                        HttpStatus.FORBIDDEN,
                        ex.getMessage()
                ));
    }

    // 409 - Database constraint
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        String message = "Duplicate entry — this record already exists.";
        if (ex.getMessage() != null && ex.getMessage().contains("uq_product_supplier")) {
            message = "This product already exists for the given supplier.";
        }
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.error(
                        HttpStatus.CONFLICT,
                        message
                ));
    }

    // 504 - Async timeout
    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public ResponseEntity<ErrorResponse<Void>> handleAsyncTimeout(AsyncRequestTimeoutException ex) {
        log.warn("Async request timed out", ex);
        return ResponseEntity
                .status(HttpStatus.GATEWAY_TIMEOUT)
                .body(ErrorResponse.error(
                        HttpStatus.GATEWAY_TIMEOUT,
                        "Request took too long. Please try again."
                ));
    }

    // ResponseStatusException
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse<Void>> handleResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String message = ex.getReason() != null
                ? ex.getReason()
                : status.getReasonPhrase();
        return ResponseEntity
                .status(status)
                .body(ErrorResponse.error(
                        status,
                        message
                ));
    }

    // 400 - Illegal argument
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse<Void>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.error(
                        HttpStatus.BAD_REQUEST,
                        ex.getMessage()
                ));
    }

    // 409 - Illegal state
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse<Void>> handleIllegalState(IllegalStateException ex) {
        log.warn("Illegal state: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.error(
                        HttpStatus.CONFLICT,
                        ex.getMessage()
                ));
    }

    // 500 - Unexpected error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse<Void>> handleGeneric(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.error(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        ex.getClass().getSimpleName() + ": " + ex.getMessage()
                ));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse<Void>> handleDataAccess(DataAccessException ex) {
        log.error("Database error", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.error(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "A database error occurred. Please try again later."
                ));
    }
}