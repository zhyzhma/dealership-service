package ru.kirillvodu.orders.application.contracts.DTO.read;

import ru.kirillvodu.orders.application.contracts.DTO.read.CarModelReadDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record EngineReadDTO(
        UUID id,
        String name,
        BigDecimal price,
        List<CarModelReadDTO> compatibleModels,
        String fuelType,
        Double volume,
        Integer power) {
}
