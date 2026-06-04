package ru.kirillvodu.orders.infrastructure.storage.DTO;

import java.math.BigDecimal;
import java.util.UUID;

public record StorageCarDTO(
        UUID id,
        BigDecimal price,
        UUID model,
        String color,
        UUID engineId,
        UUID bodyworkId,
        UUID interiorId,
        UUID steeringWheelId,
        UUID transmissionId,
        UUID wheelsId
) {
}
