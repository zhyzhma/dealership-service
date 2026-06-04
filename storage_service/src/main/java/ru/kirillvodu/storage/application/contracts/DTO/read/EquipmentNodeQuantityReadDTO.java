package ru.kirillvodu.storage.application.contracts.DTO.read;

import java.util.UUID;

public record EquipmentNodeQuantityReadDTO(UUID id, UUID nodeId, String type, int inStorage, int reserved) {
}
