package ru.kirillvodu.storage.application.exceptions;

import ru.kirillvodu.storage.application.exceptions.ApplicationException;

import java.util.UUID;

public class AuthenticationException extends ApplicationException {
    private AuthenticationException(String message) {
        super(message);
    }

    public static AuthenticationException ClientNotFound(UUID authId) {
        return new AuthenticationException("Client with authentication id "
                + authId.toString() + " not found");
    }

    public static AuthenticationException DealershipManagerNotFound(UUID authId) {
        return new AuthenticationException("Dealership manager with authentication id "
                + authId.toString() + " not found");
    }
}
