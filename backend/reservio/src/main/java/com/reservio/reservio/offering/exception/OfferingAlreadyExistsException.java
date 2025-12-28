package com.reservio.reservio.offering.exception;

public class OfferingAlreadyExistsException extends RuntimeException {
    public OfferingAlreadyExistsException(String message) {
        super(message);
    } 
}