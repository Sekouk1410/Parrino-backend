package com.parrainage.schoolsponsorship.exception;

/**
 * Exception levée lors de requêtes malformées
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}