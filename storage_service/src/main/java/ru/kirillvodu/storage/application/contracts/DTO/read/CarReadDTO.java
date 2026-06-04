package ru.kirillvodu.storage.application.contracts.DTO.read;

import java.math.BigDecimal;
import java.util.UUID;

public record CarReadDTO(
        UUID id,
        BigDecimal basePrice,
        UUID carModel,
        String color,
        UUID engineId,
        UUID bodyworkId,
        UUID interiorId,
        UUID steeringWheelId,
        UUID transmissionId,
        UUID wheelsId,
        boolean reserved) {
}
