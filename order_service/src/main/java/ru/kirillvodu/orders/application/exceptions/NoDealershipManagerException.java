package ru.kirillvodu.orders.application.exceptions;

import ru.kirillvodu.orders.application.exceptions.ApplicationException;

public class NoDealershipManagerException extends ApplicationException {
    private NoDealershipManagerException(String message) {
        super(message);
    }

    public static NoDealershipManagerException placingCarOrder() {
        return new NoDealershipManagerException("Can't place the order: there are no managers");
    }


}
