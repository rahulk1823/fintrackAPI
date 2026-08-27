package com.fintrack.fintrackAPI.transactions.exception;

/**
 * Exception thrown when transaction validation fails
 */
public class InvalidTransactionException extends RuntimeException {
    public InvalidTransactionException(String message) {
        super(message);
    }
    
    public InvalidTransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}
