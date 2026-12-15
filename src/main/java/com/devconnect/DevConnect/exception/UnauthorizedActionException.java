package com.devconnect.DevConnect.exception;

/** 403 Forbidden: the caller does not have permission to perform this action. */
public class UnauthorizedActionException extends RuntimeException {

    public UnauthorizedActionException(String message) {
        super(message);
    }
}
