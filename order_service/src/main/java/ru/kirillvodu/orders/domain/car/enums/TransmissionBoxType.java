package ru.kirillvodu.orders.domain.car.enums;

import ru.kirillvodu.orders.domain.exceptions.InvalidTypeException;

import java.util.Arrays;

public enum TransmissionBoxType {
    MANUAL,
    AUTOMATIC;

    public static TransmissionBoxType fromString(String name) {
        String upperName = name.toUpperCase();

        return Arrays.stream(TransmissionBoxType.values())
                .filter(e -> e.name().equals(upperName))
                .findFirst()
                .orElseThrow(() -> InvalidTypeException.noSuchType("Transmission box type", upperName));
    }
}
