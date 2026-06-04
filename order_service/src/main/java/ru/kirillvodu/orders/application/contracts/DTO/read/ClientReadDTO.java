package ru.kirillvodu.orders.application.contracts.DTO.read;

import java.math.BigDecimal;
import java.util.UUID;

public record ClientReadDTO(UUID id, BigDecimal balance) {
}
