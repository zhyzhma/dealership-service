package ru.kirillvodu.storage.domain.enums;

import ru.kirillvodu.storage.domain.exceptions.InvalidTypeException;

import java.util.Arrays;

public enum AssemblyOrderStatus {
    CREATED,
    ASSEMBLED,
    FAIL;

    public static AssemblyOrderStatus fromString(String name) {
        String upperName = name.toUpperCase();

        return Arrays.stream(AssemblyOrderStatus.values())
                .filter(e -> e.name().equals(upperName))
                .findFirst()
                .orElseThrow(() -> InvalidTypeException.noSuchType("Assembly order status type", upperName));
    }
}

