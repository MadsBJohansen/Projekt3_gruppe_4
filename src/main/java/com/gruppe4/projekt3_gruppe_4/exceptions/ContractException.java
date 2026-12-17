package com.gruppe4.projekt3_gruppe_4.exceptions;

public class ContractException extends RuntimeException {
    // Ansvarlig: Mads Johansen
    public ContractException(String message) {
        super(message);
    }

    // Ansvarlig: Aleni Agami
    public ContractException(String message, Throwable cause) {
        super(message, cause);
    }
}
