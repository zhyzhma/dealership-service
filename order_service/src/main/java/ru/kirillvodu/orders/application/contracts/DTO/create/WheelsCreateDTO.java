package ru.kirillvodu.orders.application.contracts.DTO.create;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record WheelsCreateDTO(
        String name,
        BigDecimal price,
        List<UUID> compatibleModels) {
}
