package ru.kirillvodu.storage.application.contracts.DTO.update;

import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;

import java.util.UUID;

public record AssemblyOrderUpdateDTO(UUID id, UUID orderId,
                                     String orderType, AssemblyOrderStatus status) {
}
