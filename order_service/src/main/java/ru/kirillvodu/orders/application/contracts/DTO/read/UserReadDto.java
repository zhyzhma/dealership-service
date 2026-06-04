package ru.kirillvodu.orders.application.contracts.DTO.read;

import java.util.UUID;

public record UserReadDto(UUID authenticationId, String username) {
}
