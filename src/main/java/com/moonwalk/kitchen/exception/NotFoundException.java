package com.moonwalk.kitchen.exception;

/** The requested restaurant / order does not exist (HTTP 404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
