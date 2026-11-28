package com.spawellness.exception;

public class SlotUnavailableException extends ConflictException {
    public SlotUnavailableException(String message) {
        super(message);
    }
}
