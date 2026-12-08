package com.moonwalk.kitchen.exception;

/** The request is well-formed but makes no sense for the current data (HTTP 400). */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
