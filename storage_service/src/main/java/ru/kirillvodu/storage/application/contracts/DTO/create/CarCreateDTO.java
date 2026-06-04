package ru.kirillvodu.storage.application.contracts.DTO.create;

import java.math.BigDecimal;
import java.util.UUID;

public record CarCreateDTO(
        BigDecimal basePrice,
        UUID carModel,
        String color,
        UUID engineId,
        UUID bodyworkId,
        UUID interiorId,
        UUID steeringWheelId,
        UUID transmissionId,
        UUID wheelsId) {
}
