package ru.kirillvodu.orders.domain.exceptions;

import ru.kirillvodu.orders.domain.exceptions.DomainException;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;

public class InvalidStateOperationException extends DomainException {
    private InvalidStateOperationException(String message) {
        super(message);
    }

    public static InvalidStateOperationException availableCarOrderState
            (AvailableCarOrderStateValue from, AvailableCarOrderStateValue to) {
        return new InvalidStateOperationException("Available car order can't go from "
                                        + from.name() + " to " + to.name());
    }

    public static InvalidStateOperationException customCarOrderState
            (CustomCarOrderStateValue from, CustomCarOrderStateValue to) {
        return new InvalidStateOperationException("Custom car order can't go from "
                + from.name() + " to " + to.name());
    }
}
