package com.loganathan.techstore.notification.service;

public final class NotificationExceptions {
    private NotificationExceptions() { }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) { super(message); }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) { super(message); }
    }
}
