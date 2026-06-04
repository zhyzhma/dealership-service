package ru.kirillvodu.orders.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.orders.application.abstactions.repositories.AuthentificationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.BasicConfigurationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.CustomCarOrderRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.DealershipManagerRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.*;
import ru.kirillvodu.orders.application.abstactions.security.CurrentUserProvider;
import ru.kirillvodu.orders.application.abstactions.security.UserSynchronizer;
import ru.kirillvodu.orders.application.abstactions.storage.EventService;
import ru.kirillvodu.orders.application.abstactions.storage.events.CustomCarOrderSentForApprovalEvent;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderClientActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderManagerActionDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.CustomCarOrderMapper;
import ru.kirillvodu.orders.application.servicies.CustomCarOrderService;
import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.equipment_nodes.*;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrder;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomCarOrderServiceTest {

    @Mock private CustomCarOrderRepository orderRepository;
    @Mock private BodyworkRepository bodyworkRepository;
    @Mock private EngineRepository engineRepository;
    @Mock private InteriorRepository interiorRepository;
    @Mock private SteeringWheelRepository steeringWheelRepository;
    @Mock private TransmissionRepository transmissionRepository;
    @Mock private WheelsRepository wheelsRepository;
    @Mock private DealershipManagerRepository managerRepository;
    @Mock private BasicConfigurationRepository basicConfigurationRepository;
    @Mock private AuthentificationRepository authentificationRepository;
    @Mock private CurrentUserProvider currentUserProvider;
    @Mock private CustomCarOrderMapper mapper;
    @Mock private UserSynchronizer userSynchronizer;
    @Mock private EventService eventService;

    @InjectMocks
    private CustomCarOrderService service;

    @Test
    void payOrder_success_publishesOrderSentForApprovalWithAllNodeIds() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        UUID authId = UUID.randomUUID();
        UUID engineId = UUID.randomUUID();
        UUID bodyworkId = UUID.randomUUID();
        UUID interiorId = UUID.randomUUID();
        UUID steeringWheelId = UUID.randomUUID();
        UUID transmissionId = UUID.randomUUID();
        UUID wheelsId = UUID.randomUUID();

        Client client = new Client(UUID.randomUUID(), new Account());

        Engine engine = mock(Engine.class);
        Bodywork bodywork = mock(Bodywork.class);
        Interior interior = mock(Interior.class);
        SteeringWheel steeringWheel = mock(SteeringWheel.class);
        Transmission transmission = mock(Transmission.class);
        Wheels wheels = mock(Wheels.class);

        when(engine.id()).thenReturn(engineId);
        when(bodywork.id()).thenReturn(bodyworkId);
        when(interior.id()).thenReturn(interiorId);
        when(steeringWheel.id()).thenReturn(steeringWheelId);
        when(transmission.id()).thenReturn(transmissionId);
        when(wheels.id()).thenReturn(wheelsId);

        CarEquipment equipment = mock(CarEquipment.class);
        when(equipment.engine()).thenReturn(engine);
        when(equipment.bodywork()).thenReturn(bodywork);
        when(equipment.interior()).thenReturn(interior);
        when(equipment.steeringWheel()).thenReturn(steeringWheel);
        when(equipment.transmission()).thenReturn(transmission);
        when(equipment.wheels()).thenReturn(wheels);

        Car car = mock(Car.class);
        when(car.equipment()).thenReturn(equipment);

        CustomCarOrder order = mock(CustomCarOrder.class);
        CustomCarOrder savedOrder = mock(CustomCarOrder.class);
        when(savedOrder.getId()).thenReturn(orderId);
        when(savedOrder.getCar()).thenReturn(car);

        when(orderRepository.getById(orderId)).thenReturn(Optional.of(order));
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(authId);
        when(authentificationRepository.getClientByAuthentificationId(authId)).thenReturn(Optional.of(client));
        when(orderRepository.save(order)).thenReturn(savedOrder);

        // Act
        service.payOrder(new OrderClientActionDTO(orderId));

        // Assert
        verify(order).pay(client);
        verify(orderRepository).save(order);

        ArgumentCaptor<CustomCarOrderSentForApprovalEvent> captor = ArgumentCaptor.forClass(CustomCarOrderSentForApprovalEvent.class);
        verify(eventService).save(eq("custom-car-order-sent-for-approval"), captor.capture());

        CustomCarOrderSentForApprovalEvent event = captor.getValue();
        assertThat(event.orderId()).isEqualTo(orderId);
        assertThat(event.nodeIds()).containsExactlyInAnyOrder(
                engineId, bodyworkId, interiorId, steeringWheelId, transmissionId, wheelsId);
    }

    @Test
    void payOrder_throwsObjectNotFound_whenOrderNotFound() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        when(orderRepository.getById(orderId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ObjectNotFoundException.class,
                () -> service.payOrder(new OrderClientActionDTO(orderId)));
        verify(eventService, never()).save(any(), any());
    }

    @Test
    void cancelOrderByManager_success_cancelsOrderAndReturnsDto() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        UUID authId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        CustomCarOrder order = mock(CustomCarOrder.class);
        CustomCarOrder savedOrder = mock(CustomCarOrder.class);

        when(orderRepository.getById(orderId)).thenReturn(Optional.of(order));
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(authId);
        when(authentificationRepository.getDealershipManagerByAuthentificationId(authId))
                .thenReturn(Optional.of(manager));
        when(orderRepository.save(order)).thenReturn(savedOrder);

        // Act
        service.cancelOrderByManager(new OrderManagerActionDTO(orderId));

        // Assert
        verify(order).cancel(manager);
        verify(orderRepository).save(order);
    }

    @Test
    void cancelOrderByManager_throwsObjectNotFound_whenOrderNotFound() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        when(orderRepository.getById(orderId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ObjectNotFoundException.class,
                () -> service.cancelOrderByManager(new OrderManagerActionDTO(orderId)));
        verify(orderRepository, never()).save(any());
    }
}
