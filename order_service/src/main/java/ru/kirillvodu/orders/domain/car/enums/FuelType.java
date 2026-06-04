package ru.kirillvodu.orders.domain.car.enums;

import ru.kirillvodu.orders.domain.exceptions.InvalidTypeException;

import java.util.Arrays;

public enum FuelType {
    PETROL,
    DIESEL,
    ELECTRICITY;

    public static FuelType fromString(String name) {
        String upperName = name.toUpperCase();

        return Arrays.stream(FuelType.values())
                .filter(e -> e.name().equals(upperName))
                .findFirst()
                .orElseThrow(() -> InvalidTypeException.noSuchType("Fuel type", upperName));
    }
}
