package ru.kirillvodu.orders.application.contracts.DTO.create;

import java.math.BigDecimal;
import java.util.UUID;

public record ClientCreateDTO(UUID authId, BigDecimal balance) {
}
