package ru.kirillvodu.orders.application.contracts.DTO.update;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record TransmissionUpdateDTO(
        UUID id,
        String name,
        BigDecimal price,
        List<UUID> compatibleModels,
        String transmissionBoxType,
        String driveType) {
}
