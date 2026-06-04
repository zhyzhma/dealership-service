package ru.kirillvodu.storage.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.storage.application.abstactions.repositories.AssemblyOrderRepository;
import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.orders.AssemblyOrder;
import ru.kirillvodu.storage.infrastructure.kafka.events.AvailableCarOrderSentForApprovalEvent;
import ru.kirillvodu.storage.infrastructure.kafka.events.CustomCarOrderSentForApprovalEvent;
import ru.kirillvodu.storage.infrastructure.persistence.entities.AvailableEquipmentNodeEntity;
import ru.kirillvodu.storage.infrastructure.persistence.entities.CarEntity;
import ru.kirillvodu.storage.infrastructure.persistence.entities.OutboxEventEntity;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AvailableCarEntityRepository;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AvailableEquipmentNodeEntityRepository;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.OutboxEventEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaOrderEventListenerTest {

    @Mock private AssemblyOrderRepository assemblyOrderRepository;
    @Mock private OutboxEventEntityRepository outboxRepository;
    @Mock private AvailableEquipmentNodeEntityRepository nodeRepository;
    @Mock private AvailableCarEntityRepository carRepository;

    private KafkaOrderEventListener listener;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        listener = new KafkaOrderEventListener(objectMapper, assemblyOrderRepository,
                outboxRepository, nodeRepository, carRepository);
    }

    @Test
    void onAvailableCarOrderSentForApproval_success_reservesCarSavesOrderAndWritesApprovedToOutbox() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID carId = UUID.randomUUID();
        CarEntity car = mock(CarEntity.class);
        when(car.isReserved()).thenReturn(false);
        when(carRepository.findByIdAndRemovedFalse(carId)).thenReturn(Optional.of(car));
        when(assemblyOrderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String message = objectMapper.writeValueAsString(
                new AvailableCarOrderSentForApprovalEvent(orderId, carId));

        listener.onAvailableCarOrderSentForApproval(message);

        verify(car).setReserved(true);
        verify(carRepository).save(car);

        ArgumentCaptor<AssemblyOrder> orderCaptor = ArgumentCaptor.forClass(AssemblyOrder.class);
        verify(assemblyOrderRepository).save(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getOrderId()).isEqualTo(orderId);
        assertThat(orderCaptor.getValue().getStatus()).isEqualTo(AssemblyOrderStatus.CREATED);

        ArgumentCaptor<OutboxEventEntity> outboxCaptor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxRepository).save(outboxCaptor.capture());
        assertThat(outboxCaptor.getValue().getEventType()).isEqualTo("order-approved");
        assertThat(outboxCaptor.getValue().getPayload()).contains(orderId.toString());
    }

    @Test
    void onAvailableCarOrderSentForApproval_carNotFound_failsOrderAndWritesRejectedToOutbox() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID carId = UUID.randomUUID();
        when(carRepository.findByIdAndRemovedFalse(carId)).thenReturn(Optional.empty());
        when(assemblyOrderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String message = objectMapper.writeValueAsString(
                new AvailableCarOrderSentForApprovalEvent(orderId, carId));

        listener.onAvailableCarOrderSentForApproval(message);

        ArgumentCaptor<AssemblyOrder> orderCaptor = ArgumentCaptor.forClass(AssemblyOrder.class);
        verify(assemblyOrderRepository).save(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getStatus()).isEqualTo(AssemblyOrderStatus.FAIL);

        ArgumentCaptor<OutboxEventEntity> outboxCaptor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxRepository).save(outboxCaptor.capture());
        assertThat(outboxCaptor.getValue().getEventType()).isEqualTo("order-rejected");
        verify(carRepository, never()).save(any());
    }

    @Test
    void onAvailableCarOrderSentForApproval_carAlreadyReserved_failsOrderAndWritesRejectedToOutbox() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID carId = UUID.randomUUID();
        CarEntity car = mock(CarEntity.class);
        when(car.isReserved()).thenReturn(true);
        when(carRepository.findByIdAndRemovedFalse(carId)).thenReturn(Optional.of(car));
        when(assemblyOrderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String message = objectMapper.writeValueAsString(
                new AvailableCarOrderSentForApprovalEvent(orderId, carId));

        listener.onAvailableCarOrderSentForApproval(message);

        ArgumentCaptor<AssemblyOrder> orderCaptor = ArgumentCaptor.forClass(AssemblyOrder.class);
        verify(assemblyOrderRepository).save(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getStatus()).isEqualTo(AssemblyOrderStatus.FAIL);

        ArgumentCaptor<OutboxEventEntity> outboxCaptor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxRepository).save(outboxCaptor.capture());
        assertThat(outboxCaptor.getValue().getEventType()).isEqualTo("order-rejected");
    }

    @Test
    void onCustomCarOrderSentForApproval_allNodesAvailable_reservesNodesSavesOrderAndWritesApprovedToOutbox() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID nodeId1 = UUID.randomUUID();
        UUID nodeId2 = UUID.randomUUID();

        AvailableEquipmentNodeEntity node1 = mock(AvailableEquipmentNodeEntity.class);
        AvailableEquipmentNodeEntity node2 = mock(AvailableEquipmentNodeEntity.class);

        when(node1.getNodeId()).thenReturn(nodeId1);
        when(node2.getNodeId()).thenReturn(nodeId2);
        when(node1.getInStorage()).thenReturn(5);
        when(node1.getReserved()).thenReturn(2);
        when(node2.getInStorage()).thenReturn(3);
        when(node2.getReserved()).thenReturn(0);

        when(nodeRepository.findAllByNodeIdInAndRemovedFalse(List.of(nodeId1, nodeId2)))
                .thenReturn(List.of(node1, node2));
        when(assemblyOrderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String message = objectMapper.writeValueAsString(
                new CustomCarOrderSentForApprovalEvent(orderId, List.of(nodeId1, nodeId2)));

        listener.onCustomCarOrderSentForApproval(message);

        verify(node1).setReserved(3);
        verify(node2).setReserved(1);
        verify(nodeRepository, times(2)).save(any());

        ArgumentCaptor<AssemblyOrder> orderCaptor = ArgumentCaptor.forClass(AssemblyOrder.class);
        verify(assemblyOrderRepository).save(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getOrderId()).isEqualTo(orderId);
        assertThat(orderCaptor.getValue().getStatus()).isEqualTo(AssemblyOrderStatus.CREATED);

        ArgumentCaptor<OutboxEventEntity> outboxCaptor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxRepository).save(outboxCaptor.capture());
        assertThat(outboxCaptor.getValue().getEventType()).isEqualTo("order-approved");
    }

    @Test
    void onCustomCarOrderSentForApproval_nodeUnavailable_failsOrderAndWritesRejectedToOutbox() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID nodeId1 = UUID.randomUUID();
        UUID nodeId2 = UUID.randomUUID();

        AvailableEquipmentNodeEntity node1 = mock(AvailableEquipmentNodeEntity.class);
        when(node1.getNodeId()).thenReturn(nodeId1);
        when(node1.getInStorage()).thenReturn(1);
        when(node1.getReserved()).thenReturn(1); // fully reserved

        when(nodeRepository.findAllByNodeIdInAndRemovedFalse(List.of(nodeId1, nodeId2)))
                .thenReturn(List.of(node1)); // node2 not found
        when(assemblyOrderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String message = objectMapper.writeValueAsString(
                new CustomCarOrderSentForApprovalEvent(orderId, List.of(nodeId1, nodeId2)));

        listener.onCustomCarOrderSentForApproval(message);

        ArgumentCaptor<AssemblyOrder> orderCaptor = ArgumentCaptor.forClass(AssemblyOrder.class);
        verify(assemblyOrderRepository).save(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getStatus()).isEqualTo(AssemblyOrderStatus.FAIL);

        ArgumentCaptor<OutboxEventEntity> outboxCaptor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxRepository).save(outboxCaptor.capture());
        assertThat(outboxCaptor.getValue().getEventType()).isEqualTo("order-rejected");
        verify(nodeRepository, never()).save(any());
    }
}
