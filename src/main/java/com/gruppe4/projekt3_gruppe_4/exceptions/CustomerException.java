package com.gruppe4.projekt3_gruppe_4.exceptions;

public class CustomerException extends RuntimeException {
    // Ansvarlig: Mads Johansen
    public CustomerException(String message) {
        super(message);
    }

    // Ansvarlig: Aleni Agami
    public CustomerException(String message, Throwable cause) {
        super(message, cause);
    }
}
