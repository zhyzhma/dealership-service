package ru.kirillvodu.orders.application.contracts.DTO.update;

import java.math.BigDecimal;
import java.util.UUID;

public record CarUpdateDTO(
        UUID id,
        BigDecimal price,
        UUID model,
        String color,
        UUID engineId,
        UUID bodyworkId,
        UUID interiorId,
        UUID steeringWheelId,
        UUID transmissionId,
        UUID wheelsId) {
}
