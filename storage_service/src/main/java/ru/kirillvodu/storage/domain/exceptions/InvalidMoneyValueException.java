package ru.kirillvodu.storage.domain.exceptions;

public class InvalidMoneyValueException extends DomainException {
    private InvalidMoneyValueException(String message) {
        super(message);
    }

    public static InvalidMoneyValueException isNegative() {
        return new InvalidMoneyValueException("Money value can't be negative");
    }

    public static InvalidMoneyValueException wrongScale() {
        return new InvalidMoneyValueException("Money scale can't be more than 2");
    }
}
