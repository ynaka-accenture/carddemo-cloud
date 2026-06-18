package com.accenture.carddemo.exception;

/** Thrown on a business-rule violation (e.g. payment exceeds balance). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
