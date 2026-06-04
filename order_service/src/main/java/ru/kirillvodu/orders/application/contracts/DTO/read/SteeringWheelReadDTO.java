package ru.kirillvodu.orders.application.contracts.DTO.read;

import ru.kirillvodu.orders.application.contracts.DTO.read.CarModelReadDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SteeringWheelReadDTO(
        UUID id,
        String name,
        BigDecimal price,
        List<CarModelReadDTO> compatibleModels) {
}
