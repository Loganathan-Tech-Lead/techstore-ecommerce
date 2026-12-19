package com.loganathan.techstore.customer.service;

public final class CustomerExceptions {
    private CustomerExceptions() {
    }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) { super(message); }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) { super(message); }
    }
}
