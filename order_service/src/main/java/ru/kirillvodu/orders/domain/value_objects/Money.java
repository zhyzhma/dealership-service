package ru.kirillvodu.orders.domain.value_objects;

import lombok.Getter;
import ru.kirillvodu.orders.domain.exceptions.InvalidMoneyValueException;

import java.math.BigDecimal;

public class Money implements Comparable<Money> {
    @Getter
    private final BigDecimal value;

    public Money(BigDecimal value) throws InvalidMoneyValueException {
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw InvalidMoneyValueException.isNegative();
        }

        if (value.scale() > 2) {
            throw InvalidMoneyValueException.wrongScale();
        }

        this.value = value;
    }

    public Money add(Money other) throws InvalidMoneyValueException {
        return new Money(value.add(other.value));
    }

    public Money subtract(Money other) throws InvalidMoneyValueException {
        return new Money(value.subtract(other.value));
    }

    @Override
    public int compareTo(Money other) {
        return value.compareTo(other.value);
    }
}
