package ru.kirillvodu.storage.application.contracts.DTO.update;

import java.math.BigDecimal;
import java.util.UUID;

public record CarUpdateDTO(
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
