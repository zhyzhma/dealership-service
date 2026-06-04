package ru.kirillvodu.orders.application.abstactions.storage.events;

import java.util.List;
import java.util.UUID;

public record CustomCarOrderSentForApprovalEvent(UUID orderId, List<UUID> nodeIds)
        implements OrderServiceOutboundEvent {
}
