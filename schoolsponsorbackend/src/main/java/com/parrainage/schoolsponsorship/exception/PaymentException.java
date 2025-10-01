package com.parrainage.schoolsponsorship.exception;

/**
 * Exception levée lors d'erreurs de paiement
 */
public class PaymentException extends RuntimeException {

    public PaymentException(String message) {
        super(message);
    }

    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}