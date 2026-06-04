package ru.kirillvodu.orders.domain.exceptions;

public class InvalidVolumeValueException extends DomainException {
    private InvalidVolumeValueException(String message) {
        super(message);
    }

    public static InvalidVolumeValueException isNegative() {
        return new InvalidVolumeValueException("Volume value can't be negative");
    }
}
