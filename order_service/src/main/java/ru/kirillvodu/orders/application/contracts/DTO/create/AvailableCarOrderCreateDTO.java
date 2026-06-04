package ru.kirillvodu.orders.application.contracts.DTO.create;

import java.util.UUID;

public record AvailableCarOrderCreateDTO(UUID clientId, UUID carId, UUID managerId) {
}
