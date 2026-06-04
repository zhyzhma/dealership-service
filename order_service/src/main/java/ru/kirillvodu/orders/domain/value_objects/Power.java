package ru.kirillvodu.orders.domain.value_objects;

import lombok.Getter;
import ru.kirillvodu.orders.domain.exceptions.InvalidPowerValueException;

public class Power implements Comparable<Power> {
    @Getter
    private final int value;

    public Power(int value) throws InvalidPowerValueException {
        if (value < 0) {
            throw InvalidPowerValueException.isNegative();
        }

        this.value = value;
    }

    @Override
    public int compareTo(Power other) {
        return Integer.compare(value, other.value);
    }
}
