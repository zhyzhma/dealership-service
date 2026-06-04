package ru.kirillvodu.storage.infrastructure.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.kirillvodu.storage.application.abstactions.repositories.AssemblyOrderRepository;
import ru.kirillvodu.storage.domain.orders.AssemblyOrder;
import ru.kirillvodu.storage.infrastructure.kafka.enums.OrderEventType;
import ru.kirillvodu.storage.infrastructure.kafka.events.AvailableCarOrderSentForApprovalEvent;
import ru.kirillvodu.storage.infrastructure.kafka.events.CustomCarOrderSentForApprovalEvent;
import ru.kirillvodu.storage.infrastructure.kafka.events.NodesInStorageEvent;
import ru.kirillvodu.storage.infrastructure.kafka.events.NodesNotInStorageEvent;
import ru.kirillvodu.storage.infrastructure.kafka.events.OrderApprovedEvent;
import ru.kirillvodu.storage.infrastructure.kafka.events.OrderRejectedEvent;
import ru.kirillvodu.storage.infrastructure.kafka.events.SentForNodesCheckingEvent;
import ru.kirillvodu.storage.infrastructure.persistence.entities.AvailableEquipmentNodeEntity;
import ru.kirillvodu.storage.infrastructure.persistence.entities.CarEntity;
import ru.kirillvodu.storage.infrastructure.persistence.entities.OutboxEventEntity;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AvailableCarEntityRepository;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AvailableEquipmentNodeEntityRepository;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.OutboxEventEntityRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class KafkaOrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderEventListener.class);

    private final ObjectMapper objectMapper;
    private final AssemblyOrderRepository assemblyOrderRepository;
    private final OutboxEventEntityRepository outboxRepository;
    private final AvailableEquipmentNodeEntityRepository nodeRepository;
    private final AvailableCarEntityRepository carRepository;

    public KafkaOrderEventListener(ObjectMapper objectMapper,
                                   AssemblyOrderRepository assemblyOrderRepository,
                                   OutboxEventEntityRepository outboxRepository,
                                   AvailableEquipmentNodeEntityRepository nodeRepository,
                                   AvailableCarEntityRepository carRepository) {
        this.objectMapper = objectMapper;
        this.assemblyOrderRepository = assemblyOrderRepository;
        this.outboxRepository = outboxRepository;
        this.nodeRepository = nodeRepository;
        this.carRepository = carRepository;
    }

    @KafkaListener(topics = "available-car-order-sent-for-approval", groupId = "storage-service-group")
    @Transactional
    public void onAvailableCarOrderSentForApproval(String message) {
        try {
            AvailableCarOrderSentForApprovalEvent event =
                    objectMapper.readValue(message, AvailableCarOrderSentForApprovalEvent.class);
            log.info("Received AvailableCarOrderSentForApproval for orderId={}", event.orderId());

            AssemblyOrder order = AssemblyOrder.create(event.orderId(), "AVAILABLE");

            Optional<CarEntity> carOpt = carRepository.findByIdAndRemovedFalse(event.carId());
            if (carOpt.isEmpty() || carOpt.get().isReserved()) {
                log.warn("Car {} not found or reserved, failing order {}", event.carId(), event.orderId());
                order.fail();
                assemblyOrderRepository.save(order);
                saveOutboxEvent(OrderEventType.ORDER_REJECTED.value(), new OrderRejectedEvent(event.orderId(), "AVAILABLE"));
                return;
            }

            CarEntity car = carOpt.get();
            car.setReserved(true);
            carRepository.save(car);
            assemblyOrderRepository.save(order);
            saveOutboxEvent(OrderEventType.ORDER_APPROVED.value(), new OrderApprovedEvent(event.orderId(), "AVAILABLE"));
            log.info("Car {} reserved, order {} approved", event.carId(), event.orderId());
        } catch (Exception e) {
            log.error("Error handling available-car-order-sent-for-approval: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "custom-car-order-sent-for-approval", groupId = "storage-service-group")
    @Transactional
    public void onCustomCarOrderSentForApproval(String message) {
        try {
            CustomCarOrderSentForApprovalEvent event =
                    objectMapper.readValue(message, CustomCarOrderSentForApprovalEvent.class);
            log.info("Received CustomCarOrderSentForApproval for orderId={}", event.orderId());

            AssemblyOrder order = AssemblyOrder.create(event.orderId(), "CUSTOM");
            List<UUID> requestedIds = event.nodeIds();

            Map<UUID, AvailableEquipmentNodeEntity> found = nodeRepository
                    .findAllByNodeIdInAndRemovedFalse(requestedIds)
                    .stream()
                    .collect(Collectors.toMap(AvailableEquipmentNodeEntity::getNodeId, Function.identity()));

            boolean allAvailable = requestedIds.stream().allMatch(nodeId -> {
                AvailableEquipmentNodeEntity entity = found.get(nodeId);
                return entity != null && (entity.getInStorage() - entity.getReserved()) > 0;
            });

            if (!allAvailable) {
                log.warn("Not all nodes available for orderId={}, failing", event.orderId());
                order.fail();
                assemblyOrderRepository.save(order);
                saveOutboxEvent(OrderEventType.ORDER_REJECTED.value(), new OrderRejectedEvent(event.orderId(), "CUSTOM"));
                return;
            }

            requestedIds.forEach(nodeId -> {
                AvailableEquipmentNodeEntity entity = found.get(nodeId);
                entity.setReserved(entity.getReserved() + 1);
                nodeRepository.save(entity);
            });
            assemblyOrderRepository.save(order);
            saveOutboxEvent(OrderEventType.ORDER_APPROVED.value(), new OrderApprovedEvent(event.orderId(), "CUSTOM"));
            log.info("Nodes reserved, order {} approved", event.orderId());
        } catch (Exception e) {
            log.error("Error handling custom-car-order-sent-for-approval: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "sent-for-nodes-checking", groupId = "storage-service-group")
    public void onSentForNodesChecking(String message) {
        try {
            SentForNodesCheckingEvent event = objectMapper.readValue(message, SentForNodesCheckingEvent.class);
            List<UUID> requestedIds = event.equipmentNodeIds();
            log.info("Received SentForNodesChecking for orderId={}, nodes={}", event.orderId(), requestedIds);

            Map<UUID, AvailableEquipmentNodeEntity> found = nodeRepository
                    .findAllByNodeIdInAndRemovedFalse(requestedIds)
                    .stream()
                    .collect(Collectors.toMap(AvailableEquipmentNodeEntity::getNodeId, Function.identity()));

            boolean allAvailable = requestedIds.stream().allMatch(nodeId -> {
                AvailableEquipmentNodeEntity entity = found.get(nodeId);
                return entity != null && (entity.getInStorage() - entity.getReserved()) > 0;
            });

            if (allAvailable) {
                saveOutboxEvent(OrderEventType.NODES_IN_STORAGE.value(), new NodesInStorageEvent(event.orderId()));
            } else {
                saveOutboxEvent(OrderEventType.NODES_NOT_IN_STORAGE.value(), new NodesNotInStorageEvent(event.orderId()));
            }
        } catch (Exception e) {
            log.error("Error handling sent-for-nodes-checking: {}", e.getMessage(), e);
        }
    }

    private void saveOutboxEvent(String topic, Object payload) {
        try {
            outboxRepository.save(OutboxEventEntity.builder()
                    .id(UUID.randomUUID())
                    .eventType(topic)
                    .payload(objectMapper.writeValueAsString(payload))
                    .build());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbox event for topic " + topic, e);
        }
    }
}
