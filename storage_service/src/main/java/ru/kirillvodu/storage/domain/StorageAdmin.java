package ru.kirillvodu.storage.domain;

import java.util.UUID;

public record StorageAdmin(UUID id) {
    public static StorageAdmin create() {
        return new StorageAdmin(null);
    }

    public StorageAdmin withId(UUID id) {
        return new StorageAdmin(id);
    }
}
