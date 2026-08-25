package com.parcelmanagement.customer.exception;

/** Thrown when a request is malformed or violates a business rule. Maps to HTTP 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
