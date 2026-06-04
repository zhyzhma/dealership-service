package ru.kirillvodu.orders.domain.exceptions;

public class InvalidTypeException extends DomainException {
    private InvalidTypeException(String message) {
        super(message);
    }

    public static InvalidTypeException noSuchType(String type, String value) {
        return new InvalidTypeException("Invalid " + type + " value: " + value);
    }
}
