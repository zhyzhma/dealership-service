package ru.kirillvodu.orders.application.abstactions.storage.events;

import java.util.UUID;

public record AvailableCarOrderSentForApprovalEvent(UUID orderId, UUID carId)
        implements OrderServiceOutboundEvent {
}
