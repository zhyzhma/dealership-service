package ru.kirillvodu.storage.infrastructure.kafka.events;

import java.util.UUID;

public record AvailableCarOrderSentForApprovalEvent(UUID orderId, UUID carId) {
}
