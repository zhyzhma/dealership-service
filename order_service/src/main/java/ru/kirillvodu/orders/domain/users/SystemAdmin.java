package ru.kirillvodu.orders.domain.users;

import java.util.UUID;

public record SystemAdmin(UUID id) {
    public static SystemAdmin create() {
        return new SystemAdmin(null);
    }

    public SystemAdmin withId(UUID id) {
        return new SystemAdmin(id);
    }
}
