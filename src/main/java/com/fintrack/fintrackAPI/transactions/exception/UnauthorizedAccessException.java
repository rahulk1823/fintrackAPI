package com.fintrack.fintrackAPI.transactions.exception;

/**
 * Exception thrown when unauthorized access is attempted
 */
public class UnauthorizedAccessException extends RuntimeException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
    
    public UnauthorizedAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
