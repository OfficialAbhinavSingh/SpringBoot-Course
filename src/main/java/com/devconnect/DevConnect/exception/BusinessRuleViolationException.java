package com.devconnect.DevConnect.exception;

/** 422 Unprocessable Entity: the request is well-formed but breaks a business rule. */
public class BusinessRuleViolationException extends RuntimeException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
