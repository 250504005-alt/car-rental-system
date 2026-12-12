package com.carrental.exception;

/**
 * Base runtime exception for all domain and business rule violations
 * within the Car Rental System.
 */
public abstract class DomainException extends RuntimeException {

    /**
     * Constructs a new domain exception with the specified detail message.
     *
     * @param message descriptive explanation of the business rule violation
     */
    protected DomainException(String message) {
        super(message);
    }

    /**
     * Constructs a new domain exception with the specified detail message and cause.
     *
     * @param message descriptive explanation of the business rule violation
     * @param cause   underlying cause of the exception
     */
    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
