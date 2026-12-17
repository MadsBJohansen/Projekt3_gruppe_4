package com.gruppe4.projekt3_gruppe_4.exceptions;

public class ContractException extends RuntimeException {
    // Ansvarlig: MJ
    public ContractException(String message) {
        super(message);
    }

    // Ansvarlig: AA
    public ContractException(String message, Throwable cause) {
        super(message, cause);
    }
}
