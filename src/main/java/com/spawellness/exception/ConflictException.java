package com.spawellness.exception;

/** The request is valid but clashes with existing data (duplicate, still referenced, slot taken). Answered with 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
