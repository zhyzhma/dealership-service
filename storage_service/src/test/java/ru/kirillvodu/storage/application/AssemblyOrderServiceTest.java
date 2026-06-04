package ru.kirillvodu.storage.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.storage.application.abstactions.repositories.AssemblyOrderRepository;
import ru.kirillvodu.storage.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.storage.application.mappers.AssemblyOrderMapper;
import ru.kirillvodu.storage.application.servicies.AssemblyOrderService;
import ru.kirillvodu.storage.domain.orders.AssemblyOrder;
import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.exceptions.InvalidStateOperationException;
import ru.kirillvodu.storage.infrastructure.kafka.KafkaEventPublisher;
import ru.kirillvodu.storage.infrastructure.kafka.events.OrderApprovedEvent;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssemblyOrderServiceTest {

    @Mock private AssemblyOrderRepository assemblyOrderRepository;
    @Mock private AssemblyOrderMapper assemblyOrderMapper;
    @Mock private KafkaEventPublisher publisher;

    @InjectMocks
    private AssemblyOrderService service;

    @Test
    void assemble_success_movesOrderToAssembledAndPublishesEvent() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        AssemblyOrder order = AssemblyOrder.create(orderId, "AVAILABLE");
        AssemblyOrder savedOrder = AssemblyOrder.reconstruct(id, orderId, "AVAILABLE", AssemblyOrderStatus.ASSEMBLED);

        when(assemblyOrderRepository.getById(id)).thenReturn(Optional.of(order));
        when(assemblyOrderRepository.save(order)).thenReturn(savedOrder);

        // Act
        service.assemble(id);

        // Assert
        assertThat(order.getStatus()).isEqualTo(AssemblyOrderStatus.ASSEMBLED);
        verify(assemblyOrderRepository).save(order);

        ArgumentCaptor<OrderApprovedEvent> eventCaptor = ArgumentCaptor.forClass(OrderApprovedEvent.class);
        verify(publisher).publish(eq("order-approved"), eventCaptor.capture());
        assertThat(eventCaptor.getValue().orderId()).isEqualTo(orderId);
        assertThat(eventCaptor.getValue().orderType()).isEqualTo("AVAILABLE");
    }

    @Test
    void assemble_throwsNotFound_whenOrderDoesNotExist() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(assemblyOrderRepository.getById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ObjectNotFoundException.class, () -> service.assemble(id));
        verify(publisher, never()).publish(any(), any());
    }

    @Test
    void assemble_throwsInvalidState_whenOrderAlreadyAssembled() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        AssemblyOrder order = AssemblyOrder.reconstruct(id, orderId, "AVAILABLE", AssemblyOrderStatus.ASSEMBLED);

        when(assemblyOrderRepository.getById(id)).thenReturn(Optional.of(order));

        // Act & Assert
        assertThrows(InvalidStateOperationException.class, () -> service.assemble(id));
        verify(publisher, never()).publish(any(), any());
    }
}
