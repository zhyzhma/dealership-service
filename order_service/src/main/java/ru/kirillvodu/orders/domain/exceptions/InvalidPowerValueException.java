package ru.kirillvodu.orders.domain.exceptions;

public class InvalidPowerValueException extends DomainException {
    private InvalidPowerValueException(String message) {
        super(message);
    }

    public static InvalidPowerValueException isNegative() {
        return new InvalidPowerValueException("Power value can't be negative");
    }
}
