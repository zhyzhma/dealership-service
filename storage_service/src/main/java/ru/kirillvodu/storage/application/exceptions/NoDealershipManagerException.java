package ru.kirillvodu.storage.application.exceptions;

import ru.kirillvodu.storage.application.exceptions.ApplicationException;

public class NoDealershipManagerException extends ApplicationException {
    private NoDealershipManagerException(String message) {
        super(message);
    }

    public static NoDealershipManagerException placingCarOrder() {
        return new NoDealershipManagerException("Can't place the order: there are no managers");
    }


}
