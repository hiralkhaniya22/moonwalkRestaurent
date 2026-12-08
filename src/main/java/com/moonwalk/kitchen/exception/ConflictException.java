package com.moonwalk.kitchen.exception;

/** The request conflicts with the current state, e.g. duplicate name or illegal status change (HTTP 409). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
