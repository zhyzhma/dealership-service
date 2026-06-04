package ru.kirillvodu.storage.domain;

import ru.kirillvodu.storage.domain.exceptions.EquipmentNodeException;

import java.util.UUID;

public record EquipmentNodeQuantity(UUID id,
                                    UUID nodeId,
                                    String type,
                                    int inStorage,
                                    int reserved) {
    public EquipmentNodeQuantity {
        if (reserved > inStorage) {
            throw EquipmentNodeException.ReservedMoreThenInStorage();
        }
    }
    public static EquipmentNodeQuantity create(UUID nodeId, String type, int inStorage, int reserved) {
        return new EquipmentNodeQuantity(null, nodeId, type, inStorage, reserved);
    }

    public EquipmentNodeQuantity withId(UUID id) {
        return new EquipmentNodeQuantity(id, nodeId, type, inStorage, reserved);
    }
}
