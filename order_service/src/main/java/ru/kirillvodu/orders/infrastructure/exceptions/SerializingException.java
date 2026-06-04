package ru.kirillvodu.orders.infrastructure.exceptions;

public class SerializingException extends InfrastructureException {
    private SerializingException(String message) {
        super(message);
    }

    public static SerializingException CouldNotSerializeEvent(String eventType, String message) {
        return new SerializingException("Failed to serialize outbox event: " + eventType + ". Reason: " + message);
    }
}
