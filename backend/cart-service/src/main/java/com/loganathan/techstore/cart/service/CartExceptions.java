package com.loganathan.techstore.cart.service;

public final class CartExceptions {
    private CartExceptions() { }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) { super(message); }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) { super(message); }
    }
}
