package com.healthcare.exception;

import com.healthcare.constants.MessageCode;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class AuthRequestBusyException extends ResponseStatusException {
    public AuthRequestBusyException() {
        super(HttpStatus.SERVICE_UNAVAILABLE, MessageCode.AUTH_REQUEST_BUSY.getDefaultMessage());
    }
}