package com.accenture.carddemo.exception;

/** Thrown when a master record (account, card, customer, ...) is not found. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
