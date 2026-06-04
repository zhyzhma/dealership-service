package ru.kirillvodu.storage.domain.exceptions;

public class InvalidStateOperationException extends DomainException {

    public InvalidStateOperationException(String message) {
        super(message);
    }

    public static InvalidStateOperationException invalidTransition(String from, String to) {
        return new InvalidStateOperationException(
                "Cannot transition from " + from + " to " + to);
    }
}
