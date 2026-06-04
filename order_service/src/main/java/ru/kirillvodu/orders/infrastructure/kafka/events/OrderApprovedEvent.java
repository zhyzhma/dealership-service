package ru.kirillvodu.orders.infrastructure.kafka.events;

import java.util.UUID;

public record OrderApprovedEvent(UUID orderId, String orderType) {
}
