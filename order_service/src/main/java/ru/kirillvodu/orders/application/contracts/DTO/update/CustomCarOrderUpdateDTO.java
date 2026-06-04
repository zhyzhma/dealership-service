package ru.kirillvodu.orders.application.contracts.DTO.update;

import ru.kirillvodu.orders.domain.car.enums.Color;

import java.math.BigDecimal;
import java.util.UUID;

public record CustomCarOrderUpdateDTO(
        UUID id,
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
