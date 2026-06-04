package ru.kirillvodu.orders.domain.users;

import java.util.UUID;

public record StorageAdmin(UUID id) {
    public static StorageAdmin newStorageAdmin() {
        return new StorageAdmin(null);
    }

    public StorageAdmin withId(UUID id) {
        return new StorageAdmin(id);
    }
}
