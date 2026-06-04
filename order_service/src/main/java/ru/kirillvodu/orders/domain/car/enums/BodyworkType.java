package ru.kirillvodu.orders.domain.car.enums;

import ru.kirillvodu.orders.domain.exceptions.InvalidTypeException;

import java.util.Arrays;

public enum BodyworkType {
    SEDAN,
    STATION_WAGON,
    COUPE;

    public static BodyworkType fromString(String name) {
        String upperName = name.toUpperCase();

        return Arrays.stream(BodyworkType.values())
                .filter(e -> e.name().equals(upperName))
                .findFirst()
                .orElseThrow(() -> InvalidTypeException.noSuchType("Bodywork type", upperName));
    }
}
