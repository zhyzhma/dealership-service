package ru.kirillvodu.orders.application.abstactions.storage;

import ru.kirillvodu.orders.application.abstactions.storage.events.OrderServiceOutboundEvent;

public interface EventService {
    void save(String eventType, OrderServiceOutboundEvent event);
}
