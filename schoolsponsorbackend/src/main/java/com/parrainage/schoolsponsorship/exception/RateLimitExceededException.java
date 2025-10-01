package com.parrainage.schoolsponsorship.exception;

/**
 * Exception levée quand la limite de débit est dépassée
 */
public class RateLimitExceededException extends RuntimeException {

    public RateLimitExceededException(String message) {
        super(message);
    }

    public RateLimitExceededException(String message, Throwable cause) {
        super(message, cause);
    }
}