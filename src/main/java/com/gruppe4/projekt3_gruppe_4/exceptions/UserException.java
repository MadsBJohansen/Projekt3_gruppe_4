package com.gruppe4.projekt3_gruppe_4.exceptions;

public class UserException extends RuntimeException {

    // Ansvarlig: GC
    public UserException(String message) {
        super(message);
    }

    // Ansvarlig: AA
    public UserException(String message, Throwable cause) {
        super(message, cause);
    }
}
