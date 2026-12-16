package com.healthcare.exception;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.healthcare.constants.MessageCode;
import com.healthcare.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessageCode(), ex.getMessage()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(BadRequestException ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessageCode(), ex.getMessage()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(ConflictException ex) {
        log.warn("Conflict: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessageCode(), ex.getMessage()));
    }

    @ExceptionHandler(PmrAccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handlePmrAccessDenied(PmrAccessDeniedException ex) {
        log.warn("PMR access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessageCode(), ex.getMessage()));
    }

    @ExceptionHandler(AppDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppDenied(AppDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessageCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::fieldValidationMessage)
                .distinct()
                .collect(Collectors.joining("; "));
        log.warn("Request validation failed");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(MessageCode.VALIDATION_FAILED,
                        errors.isBlank() ? "Request validation failed." : errors));
    }

    private String fieldValidationMessage(FieldError error) {
        String field = error.getField();
        String code = error.getCode();
        if ("NotNull".equals(code) || "NotBlank".equals(code) || "NotEmpty".equals(code)) {
            return field + " is required";
        }
        if ("verificationToken".equals(field) && "Pattern".equals(code)) {
            return "verificationToken must be the 64-character token returned by OTP verification. Omit it for a new patient profile.";
        }
        if ("mobileNumber".equals(field) && "Pattern".equals(code)) {
            return "mobileNumber has an invalid format. Enter a valid mobile number";
        }
        String detail = error.getDefaultMessage();
        return detail == null || detail.isBlank() ? field + " is invalid" : field + " " + detail;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Spring Security access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(MessageCode.AUTH_UNAUTHORIZED));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(MessageCode.AUTH_TOKEN_INVALID));
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ApiResponse<Void>> handleNotFound(Exception ex) {
        log.warn("No endpoint found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(MessageCode.ENDPOINT_NOT_FOUND));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(MessageCode.INTERNAL_ERROR));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleResponseStatus(ResponseStatusException ex) {
        MessageCode code;
        if (ex instanceof AuthRequestBusyException) {
            code = MessageCode.AUTH_REQUEST_BUSY;
        } else {
            code = ex.getStatusCode().value() == 429 ? MessageCode.AUTH_RATE_LIMITED : MessageCode.AUTH_OTP_UNAVAILABLE;
        }
        return ResponseEntity.status(ex.getStatusCode()).body(ApiResponse.error(code, ex.getReason()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        String message = "A JSON request body is required.";
        if (ex.getCause() instanceof JsonParseException) {
            message = "Malformed JSON. Check the syntax and remove any comments.";
        } else if (ex.getCause() instanceof JsonMappingException mapping) {
            String field = mapping.getPath().stream()
                    .map(JsonMappingException.Reference::getFieldName)
                    .filter(name -> name != null && name.matches("[A-Za-z][A-Za-z0-9_]{0,63}"))
                    .collect(Collectors.joining("."));
            if (field.isEmpty()) {
                message = "The request body does not match the expected JSON format.";
            } else if (mapping instanceof InvalidFormatException invalid && invalid.getTargetType() == LocalDate.class) {
                message = field + " must be a valid date in YYYY-MM-DD format.";
            } else {
                message = field + " has an invalid value or type.";
            }
        } else if (ex.getCause() != null) {
            message = "The request body could not be read as JSON.";
        }
        return ResponseEntity.badRequest().body(ApiResponse.error(MessageCode.VALIDATION_FAILED, message));
    }
}