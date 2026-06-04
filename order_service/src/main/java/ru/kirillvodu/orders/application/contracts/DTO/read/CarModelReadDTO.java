package ru.kirillvodu.orders.application.contracts.DTO.read;

import java.util.UUID;

public record CarModelReadDTO(UUID id, String brand, String modelName) {
}
