package ru.kirillvodu.storage.application.exceptions;

import ru.kirillvodu.storage.application.exceptions.ApplicationException;

import java.util.UUID;

public class ObjectNotFoundException extends ApplicationException {
    private ObjectNotFoundException(String message) {
        super(message);
    }

    public static ObjectNotFoundException idNotExist(String objectName, UUID id) {
        return new ObjectNotFoundException(objectName + " with id " + id + " doesn't exist");
    }
}
