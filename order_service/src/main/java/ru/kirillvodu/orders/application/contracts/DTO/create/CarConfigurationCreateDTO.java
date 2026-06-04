package ru.kirillvodu.orders.application.contracts.DTO.create;

import java.math.BigDecimal;
import java.util.UUID;

public record CarConfigurationCreateDTO(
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
