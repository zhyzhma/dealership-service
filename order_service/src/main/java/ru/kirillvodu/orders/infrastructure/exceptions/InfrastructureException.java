package ru.kirillvodu.orders.infrastructure.exceptions;

public class InfrastructureException extends RuntimeException {
    public InfrastructureException(String message) {
        super(message);
    }
}