package ru.kirillvodu.storage.infrastructure.kafka.events;

import java.util.UUID;

public record OrderApprovedEvent(UUID orderId, String orderType) {
}
