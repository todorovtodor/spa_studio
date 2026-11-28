package com.spawellness.exception;

/** Answered with 404 by CustomExceptionHandler. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
