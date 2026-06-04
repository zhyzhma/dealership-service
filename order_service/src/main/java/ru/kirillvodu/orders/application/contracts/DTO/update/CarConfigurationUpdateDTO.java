package ru.kirillvodu.orders.application.contracts.DTO.update;

import java.math.BigDecimal;
import java.util.UUID;

public record CarConfigurationUpdateDTO(
        UUID id,
        UUID carModelId,
        BigDecimal basePrice,
        String color,
        UUID engineId,
        UUID bodyworkId,
        UUID interiorId,
        UUID steeringWheelId,
        UUID transmissionId,
        UUID wheelsId) {
}
