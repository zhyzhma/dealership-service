package ru.kirillvodu.orders.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarOrderRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.CustomCarOrderRepository;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrder;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrder;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;
import ru.kirillvodu.orders.domain.users.DealershipManager;
import ru.kirillvodu.orders.infrastructure.kafka.events.NodesInStorageEvent;
import ru.kirillvodu.orders.infrastructure.kafka.events.NodesNotInStorageEvent;
import ru.kirillvodu.orders.infrastructure.kafka.events.OrderApprovedEvent;
import ru.kirillvodu.orders.infrastructure.kafka.events.OrderRejectedEvent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaOrderEventListenerTest {

    @Mock private AvailableCarOrderRepository availableCarOrderRepository;
    @Mock private CustomCarOrderRepository customCarOrderRepository;

    private KafkaOrderEventListener listener;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        listener = new KafkaOrderEventListener(availableCarOrderRepository, customCarOrderRepository, objectMapper);
    }

    @Test
    void onOrderApproved_available_movesOrderToReadyForIssuing() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        AvailableCarOrder order = mock(AvailableCarOrder.class);
        when(order.getManager()).thenReturn(manager);
        when(availableCarOrderRepository.getById(orderId)).thenReturn(Optional.of(order));

        String message = objectMapper.writeValueAsString(new OrderApprovedEvent(orderId, "AVAILABLE"));

        // Act
        listener.onOrderApproved(message);

        // Assert
        verify(order).prepareForIssuing(manager);
        verify(availableCarOrderRepository).save(order);
    }

    @Test
    void onOrderApproved_available_doesNothing_whenOrderNotFound() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        when(availableCarOrderRepository.getById(orderId)).thenReturn(Optional.empty());

        String message = objectMapper.writeValueAsString(new OrderApprovedEvent(orderId, "AVAILABLE"));

        // Act
        listener.onOrderApproved(message);

        // Assert
        verify(availableCarOrderRepository, never()).save(any());
    }

    @Test
    void onOrderApproved_custom_movesOrderToReadyForIssuing() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        CustomCarOrder order = mock(CustomCarOrder.class);
        when(order.getManager()).thenReturn(manager);
        when(customCarOrderRepository.getById(orderId)).thenReturn(Optional.of(order));

        String message = objectMapper.writeValueAsString(new OrderApprovedEvent(orderId, "CUSTOM"));

        // Act
        listener.onOrderApproved(message);

        // Assert
        verify(order).prepareForIssuing(manager);
        verify(customCarOrderRepository).save(order);
    }

    @Test
    void onOrderRejected_available_whenOrderIsPaid_issuesRefund() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        AvailableCarOrder order = mock(AvailableCarOrder.class);
        when(order.getStateValue()).thenReturn(AvailableCarOrderStateValue.PAID);
        when(order.getManager()).thenReturn(manager);
        when(availableCarOrderRepository.getById(orderId)).thenReturn(Optional.of(order));

        String message = objectMapper.writeValueAsString(new OrderRejectedEvent(orderId, "AVAILABLE"));

        // Act
        listener.onOrderRejected(message);

        // Assert
        verify(order).issueRefund(manager);
        verify(availableCarOrderRepository).save(order);
    }

    @Test
    void onOrderRejected_available_whenOrderIsNotPaid_cancels() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        AvailableCarOrder order = mock(AvailableCarOrder.class);
        when(order.getStateValue()).thenReturn(AvailableCarOrderStateValue.PLACED);
        when(order.getManager()).thenReturn(manager);
        when(availableCarOrderRepository.getById(orderId)).thenReturn(Optional.of(order));

        String message = objectMapper.writeValueAsString(new OrderRejectedEvent(orderId, "AVAILABLE"));

        // Act
        listener.onOrderRejected(message);

        // Assert
        verify(order).cancel(manager);
        verify(availableCarOrderRepository).save(order);
    }

    @Test
    void onOrderRejected_custom_whenOrderIsPaid_issuesRefund() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        CustomCarOrder order = mock(CustomCarOrder.class);
        when(order.getStateValue()).thenReturn(CustomCarOrderStateValue.PAID);
        when(order.getManager()).thenReturn(manager);
        when(customCarOrderRepository.getById(orderId)).thenReturn(Optional.of(order));

        String message = objectMapper.writeValueAsString(new OrderRejectedEvent(orderId, "CUSTOM"));

        // Act
        listener.onOrderRejected(message);

        // Assert
        verify(order).issueRefund(manager);
        verify(customCarOrderRepository).save(order);
    }

    @Test
    void onNodesInStorage_approvesCustomOrder() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        CustomCarOrder order = mock(CustomCarOrder.class);
        when(customCarOrderRepository.getById(orderId)).thenReturn(Optional.of(order));

        String message = objectMapper.writeValueAsString(new NodesInStorageEvent(orderId, List.of()));

        // Act
        listener.onNodesInStorage(message);

        // Assert
        verify(order).approve();
        verify(customCarOrderRepository).save(order);
    }

    @Test
    void onNodesInStorage_doesNothing_whenOrderNotFound() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        when(customCarOrderRepository.getById(orderId)).thenReturn(Optional.empty());

        String message = objectMapper.writeValueAsString(new NodesInStorageEvent(orderId, List.of()));

        // Act
        listener.onNodesInStorage(message);

        // Assert
        verify(customCarOrderRepository, never()).save(any());
    }

    @Test
    void onNodesNotInStorage_whenOrderIsPaid_issuesRefund() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        CustomCarOrder order = mock(CustomCarOrder.class);
        when(order.getStateValue()).thenReturn(CustomCarOrderStateValue.PAID);
        when(order.getManager()).thenReturn(manager);
        when(customCarOrderRepository.getById(orderId)).thenReturn(Optional.of(order));

        String message = objectMapper.writeValueAsString(new NodesNotInStorageEvent(orderId));

        // Act
        listener.onNodesNotInStorage(message);

        // Assert
        verify(order).issueRefund(manager);
        verify(customCarOrderRepository).save(order);
    }

    @Test
    void onNodesNotInStorage_whenOrderIsNotPaid_cancels() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        CustomCarOrder order = mock(CustomCarOrder.class);
        when(order.getStateValue()).thenReturn(CustomCarOrderStateValue.PLACED);
        when(order.getManager()).thenReturn(manager);
        when(customCarOrderRepository.getById(orderId)).thenReturn(Optional.of(order));

        String message = objectMapper.writeValueAsString(new NodesNotInStorageEvent(orderId));

        // Act
        listener.onNodesNotInStorage(message);

        // Assert
        verify(order).cancel(manager);
        verify(customCarOrderRepository).save(order);
    }
}
