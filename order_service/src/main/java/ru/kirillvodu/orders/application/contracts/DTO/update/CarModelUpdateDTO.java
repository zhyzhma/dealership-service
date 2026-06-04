package ru.kirillvodu.orders.application.contracts.DTO.update;

import java.util.UUID;

public record CarModelUpdateDTO(UUID id, String brand, String modelName) {
}
