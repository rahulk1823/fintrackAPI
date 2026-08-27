package com.fintrack.fintrackAPI.expenses.exception;

/**
 * Exception thrown when expense split validation fails
 */
public class InvalidExpenseSplitException extends RuntimeException {
    public InvalidExpenseSplitException(String message) {
        super(message);
    }
    
    public InvalidExpenseSplitException(String message, Throwable cause) {
        super(message, cause);
    }
}
