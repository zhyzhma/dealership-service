package ru.kirillvodu.orders.application.contracts.DTO.read;

import ru.kirillvodu.orders.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.ClientReadDTO;

import java.sql.Timestamp;
import java.util.UUID;

public record TestDriveOrderReadDTO(UUID id, ClientReadDTO client, CarReadDTO car, Timestamp startTime) {
}
