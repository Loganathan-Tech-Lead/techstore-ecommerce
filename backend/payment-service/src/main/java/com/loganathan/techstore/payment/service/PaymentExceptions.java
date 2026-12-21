package com.loganathan.techstore.payment.service;

public final class PaymentExceptions {
    private PaymentExceptions() { }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) { super(message); }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) { super(message); }
    }
}
