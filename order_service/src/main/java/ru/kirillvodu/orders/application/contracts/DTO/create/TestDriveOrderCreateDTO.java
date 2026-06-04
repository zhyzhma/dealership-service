package ru.kirillvodu.orders.application.contracts.DTO.create;

import java.sql.Timestamp;
import java.util.UUID;

public record TestDriveOrderCreateDTO(UUID clientId, UUID carId, Timestamp startTime) {
}
