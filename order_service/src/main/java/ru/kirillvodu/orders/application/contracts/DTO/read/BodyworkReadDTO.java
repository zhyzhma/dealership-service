package ru.kirillvodu.orders.application.contracts.DTO.read;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record BodyworkReadDTO(
        UUID id,
        String name,
        BigDecimal price,
        List<CarModelReadDTO> compatibleModels,
        String bodyworkType) {
}
