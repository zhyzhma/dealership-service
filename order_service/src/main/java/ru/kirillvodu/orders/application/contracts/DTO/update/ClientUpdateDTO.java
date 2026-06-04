package ru.kirillvodu.orders.application.contracts.DTO.update;

import java.math.BigDecimal;
import java.util.UUID;

public record ClientUpdateDTO(UUID id, BigDecimal balance) {
}
