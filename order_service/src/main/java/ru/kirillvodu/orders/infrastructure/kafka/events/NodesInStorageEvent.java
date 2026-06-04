package ru.kirillvodu.orders.infrastructure.kafka.events;

import java.util.List;
import java.util.UUID;

public record NodesInStorageEvent(UUID orderId, List<UUID> confirmedNodeIds) {
}
