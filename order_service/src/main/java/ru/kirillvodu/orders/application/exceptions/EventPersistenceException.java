package ru.kirillvodu.orders.application.exceptions;

public class EventPersistenceException extends ApplicationException {

    private EventPersistenceException(String message) {
        super(message);
    }

    public static EventPersistenceException failedToStore(String eventType, String reason) {
        return new EventPersistenceException("Failed to store event '" + eventType + "': " + reason);
    }
}
