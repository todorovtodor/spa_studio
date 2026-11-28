package com.spawellness.exception;

public class SpaStudioAlreadyExistsException extends ConflictException {
    public SpaStudioAlreadyExistsException(String message) {
        super(message);
    }
}
