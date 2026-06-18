package com.accenture.carddemo.exception;

import java.time.Instant;

/** Standard error body returned to API clients. */
public record ErrorResponse(Instant timestamp, int status, String error, String message, String path) {
}
