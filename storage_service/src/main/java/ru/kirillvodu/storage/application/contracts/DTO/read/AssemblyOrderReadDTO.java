package ru.kirillvodu.storage.application.contracts.DTO.read;

import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;

import java.util.UUID;

public record AssemblyOrderReadDTO(UUID id, UUID orderId, String orderType, AssemblyOrderStatus status) {
}
