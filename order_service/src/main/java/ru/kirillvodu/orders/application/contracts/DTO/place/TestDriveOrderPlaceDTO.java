package ru.kirillvodu.orders.application.contracts.DTO.place;

import java.sql.Timestamp;
import java.util.UUID;

public record TestDriveOrderPlaceDTO(UUID carId, Timestamp startTime) {
}
