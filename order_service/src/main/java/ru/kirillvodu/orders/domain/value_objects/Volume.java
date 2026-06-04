package ru.kirillvodu.orders.domain.value_objects;

import lombok.Getter;
import ru.kirillvodu.orders.domain.exceptions.InvalidVolumeValueException;

public class Volume implements Comparable<Volume> {
    @Getter
    private final double value;

    public Volume (double value) throws InvalidVolumeValueException {
        if (value < 0) {
            throw InvalidVolumeValueException.isNegative();
        }

        this.value = value;
    }

    @Override
    public int compareTo(Volume other) {
        return Double.compare(value, other.value);
    }
}
