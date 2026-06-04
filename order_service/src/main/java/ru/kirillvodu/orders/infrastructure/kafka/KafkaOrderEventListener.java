package ru.kirillvodu.orders.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarOrderRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.CustomCarOrderRepository;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;
import ru.kirillvodu.orders.infrastructure.kafka.events.NodesInStorageEvent;
import ru.kirillvodu.orders.infrastructure.kafka.events.NodesNotInStorageEvent;
import ru.kirillvodu.orders.infrastructure.kafka.events.OrderApprovedEvent;
import ru.kirillvodu.orders.infrastructure.kafka.events.OrderRejectedEvent;

import java.util.List;
import java.util.UUID;

@Component
public class KafkaOrderEventListener {
    private static final Logger log = LoggerFactory.getLogger(KafkaOrderEventListener.class);

    private final AvailableCarOrderRepository availableCarOrderRepository;
    private final CustomCarOrderRepository customCarOrderRepository;
    private final ObjectMapper objectMapper;

    public KafkaOrderEventListener(AvailableCarOrderRepository availableCarOrderRepository,
                                   CustomCarOrderRepository customCarOrderRepository,
                                   ObjectMapper objectMapper) {
        this.availableCarOrderRepository = availableCarOrderRepository;
        this.customCarOrderRepository = customCarOrderRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-approved", groupId = "order-service-group")
    public void onOrderApproved(String message) {
        try {
            OrderApprovedEvent event = objectMapper.readValue(message, OrderApprovedEvent.class);
            UUID orderId = event.orderId();
            if (event.orderType().equals("AVAILABLE")) {
                availableCarOrderRepository.getById(orderId).ifPresentOrElse(order -> {
                    order.prepareForIssuing(order.getManager());
                    availableCarOrderRepository.save(order);
                    log.info("AvailableCarOrder {} moved to READY_FOR_ISSUING", orderId);
                }, () -> log.warn("AvailableCarOrder not found for OrderApproved: {}", orderId));
            } else {
                customCarOrderRepository.getById(orderId).ifPresentOrElse(order -> {
                    order.prepareForIssuing(order.getManager());
                    customCarOrderRepository.save(order);
                    log.info("CustomCarOrder {} moved to READY_FOR_ISSUING", orderId);
                }, () -> log.warn("CustomCarOrder not found for OrderApproved: {}", orderId));
            }
        } catch (Exception e) {
            log.error("Error handling order-approved: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "order-rejected", groupId = "order-service-group")
    public void onOrderRejected(String message) {
        try {
            OrderRejectedEvent event = objectMapper.readValue(message, OrderRejectedEvent.class);
            UUID orderId = event.orderId();
            if ("AVAILABLE".equals(event.orderType())) {
                availableCarOrderRepository.getById(orderId).ifPresentOrElse(order -> {
                    if (order.getStateValue() == AvailableCarOrderStateValue.PAID) {
                        order.issueRefund(order.getManager());
                        log.info("AvailableCarOrder {} moved to PENDING_REFUND (OrderRejected)", orderId);
                    } else {
                        order.cancel(order.getManager());
                        log.info("AvailableCarOrder {} cancelled (OrderRejected)", orderId);
                    }
                    availableCarOrderRepository.save(order);
                }, () -> log.warn("AvailableCarOrder not found for OrderRejected: {}", orderId));
            } else {
                customCarOrderRepository.getById(orderId).ifPresentOrElse(order -> {
                    if (order.getStateValue() == CustomCarOrderStateValue.PAID) {
                        order.issueRefund(order.getManager());
                        log.info("CustomCarOrder {} moved to PENDING_REFUND (OrderRejected)", orderId);
                    } else {
                        order.cancel(order.getManager());
                        log.info("CustomCarOrder {} cancelled (OrderRejected)", orderId);
                    }
                    customCarOrderRepository.save(order);
                }, () -> log.warn("CustomCarOrder not found for OrderRejected: {}", orderId));
            }
        } catch (Exception e) {
            log.error("Error handling order-rejected: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "nodes-in-storage", groupId = "order-service-group")
    public void onNodesInStorage(String message) {
        try {
            NodesInStorageEvent event = objectMapper.readValue(message, NodesInStorageEvent.class);
            UUID orderId = event.orderId();
            customCarOrderRepository.getById(orderId).ifPresentOrElse(order -> {
                order.approve();
                customCarOrderRepository.save(order);
                log.info("CustomCarOrder {} approved (NodesInStorage)", orderId);
            }, () -> log.warn("CustomCarOrder not found for NodesInStorage: {}", orderId));
        } catch (Exception e) {
            log.error("Error handling nodes-in-storage: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "nodes-not-in-storage", groupId = "order-service-group")
    public void onNodesNotInStorage(String message) {
        try {
            NodesNotInStorageEvent event = objectMapper.readValue(message, NodesNotInStorageEvent.class);
            UUID orderId = event.orderId();
            customCarOrderRepository.getById(orderId).ifPresentOrElse(order -> {
                if (order.getStateValue() == CustomCarOrderStateValue.PAID) {
                    order.issueRefund(order.getManager());
                    log.info("CustomCarOrder {} moved to PENDING_REFUND (NodesNotInStorage)", orderId);
                } else {
                    order.cancel(order.getManager());
                    log.info("CustomCarOrder {} cancelled (NodesNotInStorage)", orderId);
                }
                customCarOrderRepository.save(order);
            }, () -> log.warn("CustomCarOrder not found for NodesNotInStorage: {}", orderId));
        } catch (Exception e) {
            log.error("Error handling nodes-not-in-storage: {}", e.getMessage(), e);
        }
    }
}
