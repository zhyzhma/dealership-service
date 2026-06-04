package ru.kirillvodu.orders.domain.exceptions;

import ru.kirillvodu.orders.domain.exceptions.DomainException;

public class CarBuildException extends DomainException {
    private CarBuildException(String message) {
        super(message);
    }

    public static CarBuildException requiredParameterIsAbsent(String name) {
        return new CarBuildException("Required parameter " + name + " is not specified");
    }
}
