package ru.kirillvodu.orders.domain.car.enums;

import ru.kirillvodu.orders.domain.exceptions.InvalidTypeException;

import java.util.Arrays;

public enum DriveType {
    FRONT,
    REAR;

    public static DriveType fromString(String name) {
        String upperName = name.toUpperCase();

        return Arrays.stream(DriveType.values())
                .filter(e -> e.name().equals(upperName))
                .findFirst()
                .orElseThrow(() -> InvalidTypeException.noSuchType("Drive type", upperName));
    }
}
