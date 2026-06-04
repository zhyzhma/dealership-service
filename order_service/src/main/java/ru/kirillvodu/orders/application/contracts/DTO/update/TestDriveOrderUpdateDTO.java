package ru.kirillvodu.orders.application.contracts.DTO.update;

import java.sql.Timestamp;
import java.util.UUID;

public record TestDriveOrderUpdateDTO(UUID id, UUID clientId, UUID carId, Timestamp startTime) {
}
