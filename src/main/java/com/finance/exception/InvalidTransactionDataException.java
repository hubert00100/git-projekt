package com.finance.exception;

public class InvalidTransactionDataException extends RuntimeException {

    // tworzy wyjątek z komunikatem opisującym błędne dane transakcji
    public InvalidTransactionDataException(String message) {
        super(message);
    }

    // tworzy wyjątek z komunikatem oraz oryginalną przyczyną błędu
    public InvalidTransactionDataException(String message, Throwable cause) {
        super(message, cause);
    }
}