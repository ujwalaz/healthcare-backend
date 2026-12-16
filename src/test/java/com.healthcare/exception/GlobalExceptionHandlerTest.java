package com.healthcare.exception;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void missingFieldsAreNamedInTheValidationMessage() {
        var binding = new BeanPropertyBindingResult(new Object(), "request");
        binding.addError(new FieldError("request", "verificationToken", null, false,
                new String[]{"NotNull"}, null, "must not be null"));
        var response = handler.handleValidation(new MethodArgumentNotValidException(null, binding));
        assertEquals("verificationToken is required", response.getBody().getMessage());
    }

    @Test
    void databaseLockFailureIsRecognizedAsBusy() {
        var response = handler.handleResponseStatus(new AuthRequestBusyException());
        assertEquals(503, response.getStatusCode().value());
        assertEquals("AUTH_REQUEST_BUSY", response.getBody().getCode());
    }

    @Test
    void malformedJsonDoesNotExposeParserDetails() {
        var cause = new JsonParseException(null, "Sensitive parser input");
        var response = handler.handleUnreadableBody(unreadable(cause));
        assertEquals("Malformed JSON. Check the syntax and remove any comments.", response.getBody().getMessage());
    }

    @Test
    void invalidDateIdentifiesTheExpectedFormat() {
        var cause = InvalidFormatException.from(null, "Sensitive parser input", "invalid", LocalDate.class);
        cause.prependPath(Object.class, "dob");
        var response = handler.handleUnreadableBody(unreadable(cause));
        assertEquals("dob must be a valid date in YYYY-MM-DD format.", response.getBody().getMessage());
    }

    private HttpMessageNotReadableException unreadable(Throwable cause) {
        return new HttpMessageNotReadableException("Invalid body", cause, new MockHttpInputMessage(new byte[0]));
    }
}