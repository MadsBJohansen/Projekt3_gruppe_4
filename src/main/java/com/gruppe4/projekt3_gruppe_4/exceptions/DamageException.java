package com.gruppe4.projekt3_gruppe_4.exceptions;

public class DamageException extends RuntimeException {
    public DamageException(String message) {
        super(message);
    }

    public DamageException(String message, Throwable cause) {
        super(message, cause);
    }
}
