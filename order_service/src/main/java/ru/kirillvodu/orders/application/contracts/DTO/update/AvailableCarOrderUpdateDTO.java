package ru.kirillvodu.orders.application.contracts.DTO.update;

import java.util.UUID;

public record AvailableCarOrderUpdateDTO(UUID id, UUID clientId, UUID carId, UUID managerId) {
}
