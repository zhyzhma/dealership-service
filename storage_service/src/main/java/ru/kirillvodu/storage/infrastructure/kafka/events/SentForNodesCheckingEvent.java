package ru.kirillvodu.storage.infrastructure.kafka.events;

import java.util.List;
import java.util.UUID;

public record SentForNodesCheckingEvent(UUID orderId, List<UUID> equipmentNodeIds) {
}
