package com.fintrack.fintrackAPI.expenses.exception;

/**
 * Exception thrown when a shared expense is not found
 */
public class SharedExpenseNotFoundException extends RuntimeException {
    public SharedExpenseNotFoundException(String message) {
        super(message);
    }
    
    public SharedExpenseNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
