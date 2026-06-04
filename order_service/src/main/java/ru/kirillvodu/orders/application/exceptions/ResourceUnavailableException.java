package ru.kirillvodu.orders.application.exceptions;

public class ResourceUnavailableException extends ApplicationException {

    private ResourceUnavailableException(String message) {
        super(message);
    }

    public static ResourceUnavailableException unavailable(String details) {
        return new ResourceUnavailableException("Required resource is unavailable: " + details);
    }
}
