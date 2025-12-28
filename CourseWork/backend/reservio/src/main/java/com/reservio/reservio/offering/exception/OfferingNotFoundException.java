package com.reservio.reservio.offering.exception;

public class OfferingNotFoundException extends RuntimeException {
    public OfferingNotFoundException(String message) {
        super(message);
    }
}