package com.gruppe4.projekt3_gruppe_4.exceptions;


//
public class CarException extends RuntimeException {
    // Ansvarlig: Aleni Agami
    public CarException(String message) {
        super(message);
    }

    // Ansvarlig: Aleni Agami
    public CarException(String message, Throwable cause) {
        super(message, cause);
    }
}
