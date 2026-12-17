package com.gruppe4.projekt3_gruppe_4.exceptions;

public class UserException extends RuntimeException {

    // Ansvarlig: Gustav Clement
    public UserException(String message) {
        super(message);
    }

    // Ansvarlig: Aleni Agami
    public UserException(String message, Throwable cause) {
        super(message, cause);
    }
}
