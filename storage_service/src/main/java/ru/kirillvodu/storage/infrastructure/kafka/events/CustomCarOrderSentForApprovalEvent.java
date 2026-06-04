package ru.kirillvodu.storage.infrastructure.kafka.events;

import java.util.List;
import java.util.UUID;

public record CustomCarOrderSentForApprovalEvent(UUID orderId, List<UUID> nodeIds) {
}
