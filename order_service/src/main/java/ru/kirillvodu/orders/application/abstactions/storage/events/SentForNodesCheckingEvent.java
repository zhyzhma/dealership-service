package ru.kirillvodu.orders.application.abstactions.storage.events;

import java.util.List;
import java.util.UUID;

public record SentForNodesCheckingEvent(UUID orderId, List<UUID> equipmentNodeIds)
    implements OrderServiceOutboundEvent{
}
