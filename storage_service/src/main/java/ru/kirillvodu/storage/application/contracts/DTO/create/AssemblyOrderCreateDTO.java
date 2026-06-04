package ru.kirillvodu.storage.application.contracts.DTO.create;

import java.util.UUID;

public record AssemblyOrderCreateDTO(UUID orderId, String orderType) {
}
