package ru.kirillvodu.orders.domain.car.enums;

import ru.kirillvodu.orders.domain.exceptions.InvalidTypeException;

import java.util.Arrays;

public enum Color {
    BLACK,
    GREY,
    WHITE,
    RED,
    ORANGE,
    YELLOW,
    GREEN,
    BLUE,
    PURPLE,
    PINK;

    public static Color fromString(String name) {
        String upperName = name.toUpperCase();

        return Arrays.stream(Color.values())
                .filter(e -> e.name().equals(upperName))
                .findFirst()
                .orElseThrow(() -> InvalidTypeException.noSuchType("Color type", upperName));
    }
}
