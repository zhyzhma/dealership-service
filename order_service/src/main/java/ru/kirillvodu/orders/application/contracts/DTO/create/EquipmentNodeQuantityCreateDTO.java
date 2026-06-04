package ru.kirillvodu.orders.application.contracts.DTO.create;

import java.util.UUID;

public record EquipmentNodeQuantityCreateDTO(UUID nodeId, String type, int inStorage, int reserved) {
}
