package ru.kirillvodu.orders.domain.exceptions;

public class InsufficientFundsException extends DomainException {
    private InsufficientFundsException(String message) {
        super(message);
    }

    public static InsufficientFundsException failedCarPayment() {
        return new InsufficientFundsException("You're too poor to buy this car :(");
    }
}
