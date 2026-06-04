package ru.kirillvodu.orders.infrastructure.kafka.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.storage.EventService;
import ru.kirillvodu.orders.application.abstactions.storage.events.OrderServiceOutboundEvent;
import ru.kirillvodu.orders.application.exceptions.EventPersistenceException;
import ru.kirillvodu.orders.infrastructure.persistence.entities.OutboxEventEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.OutboxEventRepository;

import java.util.UUID;

@Service
public class OutboxEventService implements EventService {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OutboxEventService(OutboxEventRepository outboxEventRepository,
                              ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void save(String eventType, OrderServiceOutboundEvent event) {
        String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw EventPersistenceException.failedToStore(eventType, e.getMessage());
        }
        outboxEventRepository.save(OutboxEventEntity.builder()
                .id(UUID.randomUUID())
                .eventType(eventType)
                .payload(payload)
                .build());
    }
}
