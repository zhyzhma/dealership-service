package ru.kirillvodu.orders.application.contracts.DTO.read;

import java.math.BigDecimal;
import java.util.UUID;

public record CarReadDTO(
        UUID id,
        BigDecimal basePrice,
        BigDecimal totalPrice,
        CarModelReadDTO model,
        String color,
        CarEquipmentReadDTO equipment) {
}
