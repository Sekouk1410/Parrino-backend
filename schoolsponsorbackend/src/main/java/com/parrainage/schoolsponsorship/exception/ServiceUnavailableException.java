package com.parrainage.schoolsponsorship.exception;

/**
 * Exception levée quand un service externe est indisponible
 */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }

    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}