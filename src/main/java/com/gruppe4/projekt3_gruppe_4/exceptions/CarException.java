package com.gruppe4.projekt3_gruppe_4.exceptions;


//
public class CarException extends RuntimeException {
    // Ansvarlig: AA
    public CarException(String message) {
        super(message);
    }

    // Ansvarlig: AA
    public CarException(String message, Throwable cause) {
        super(message, cause);
    }
}
