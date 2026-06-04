package ru.kirillvodu.orders.application.contracts.DTO.update;

import java.util.UUID;

public record EquipmentNodeQuantityUpdateDTO(UUID id, UUID nodeId, String type, int inStorage, int reserved) {
}
