package com.spawellness.exception;

public class ProfessionNotFoundException extends RuntimeException {
    public ProfessionNotFoundException(String message) {
        super(message);
    }
}

