package ru.kirillvodu.orders.infrastructure.kafka.events;

import java.util.UUID;

public record NodesNotInStorageEvent(UUID orderId) {
}
