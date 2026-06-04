package ru.kirillvodu.orders.infrastructure.kafka.events;

import java.util.UUID;

public record OrderRejectedEvent(UUID orderId, String orderType) {
}
