package ru.kirillvodu.storage.infrastructure.kafka.events;

import java.util.UUID;

public record OrderRejectedEvent(UUID orderId, String orderType) {
}
