package ru.kirillvodu.orders.application.abstactions.storage.events;

import java.util.List;
import java.util.UUID;

public record OrderSentForApprovalEvent(UUID orderId, String orderType, UUID carId, List<UUID> nodeIds)
        implements OrderServiceOutboundEvent {
}
