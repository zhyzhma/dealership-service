package ru.kirillvodu.orders.domain.exceptions;

import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;

public class PermissionException extends DomainException {
    private PermissionException(String message) {
        super(message);
    }

    public static PermissionException availableCarOrder(AvailableCarOrderStateValue value) {
        return new PermissionException("You don't have enough rights to change order state to " + value.name());
    }

    public static PermissionException customCarOrder(CustomCarOrderStateValue value) {
        return new PermissionException("You don't have enough rights to change order state to " + value.name());
    }
}
