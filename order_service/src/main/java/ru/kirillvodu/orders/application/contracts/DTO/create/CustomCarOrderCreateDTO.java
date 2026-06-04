package ru.kirillvodu.orders.application.contracts.DTO.create;

import ru.kirillvodu.orders.domain.car.enums.Color;

import java.math.BigDecimal;
import java.util.UUID;

public record CustomCarOrderCreateDTO(
        UUID clientId,
        UUID managerId,
        UUID carModelId,
        Color color,
        BigDecimal basePrice,
        UUID engineId,
        UUID bodyworkId,
        UUID interiorId,
        UUID steeringWheelId,
        UUID transmissionId,
        UUID wheelsId
) {}
