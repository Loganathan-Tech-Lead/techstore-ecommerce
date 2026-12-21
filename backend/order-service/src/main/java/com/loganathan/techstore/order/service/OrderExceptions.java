package com.loganathan.techstore.order.service;

public final class OrderExceptions {
    private OrderExceptions() { }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) { super(message); }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) { super(message); }
    }
}
