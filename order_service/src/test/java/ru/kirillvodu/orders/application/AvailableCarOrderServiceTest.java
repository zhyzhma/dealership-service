package ru.kirillvodu.orders.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.orders.application.abstactions.repositories.AuthentificationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarOrderRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.DealershipManagerRepository;
import ru.kirillvodu.orders.application.abstactions.security.CurrentUserProvider;
import ru.kirillvodu.orders.application.abstactions.security.UserSynchronizer;
import ru.kirillvodu.orders.application.abstactions.storage.EventService;
import ru.kirillvodu.orders.application.abstactions.storage.events.AvailableCarOrderSentForApprovalEvent;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderClientActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderManagerActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.place.AvailableCarOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.AvailableCarOrderReadDTO;
import ru.kirillvodu.orders.application.exceptions.NoDealershipManagerException;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.AvailableCarOrderMapper;
import ru.kirillvodu.orders.application.servicies.AvailableCarOrderService;
import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrder;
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
class AvailableCarOrderServiceTest {

    @Mock private AvailableCarOrderRepository orderRepository;
    @Mock private AvailableCarRepository carRepository;
    @Mock private DealershipManagerRepository managerRepository;
    @Mock private AuthentificationRepository authentificationRepository;
    @Mock private CurrentUserProvider currentUserProvider;
    @Mock private AvailableCarOrderMapper mapper;
    @Mock private UserSynchronizer userSynchronizer;
    @Mock private EventService eventService;

    @InjectMocks
    private AvailableCarOrderService service;

    @Test
    void placeOrder_success_savesOrderAndReturnsDto() {
        // Arrange
        UUID carId = UUID.randomUUID();
        UUID authId = UUID.randomUUID();
        Car car = mock(Car.class);
        Client client = new Client(UUID.randomUUID(), new Account());
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        AvailableCarOrder savedOrder = mock(AvailableCarOrder.class);
        AvailableCarOrderReadDTO dto = mock(AvailableCarOrderReadDTO.class);

        when(carRepository.getById(carId)).thenReturn(Optional.of(car));
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(authId);
        when(authentificationRepository.getClientByAuthentificationId(authId)).thenReturn(Optional.of(client));
        when(managerRepository.getAll()).thenReturn(List.of(manager));
        when(orderRepository.save(any())).thenReturn(savedOrder);
        when(mapper.toDto(savedOrder)).thenReturn(dto);

        // Act
        AvailableCarOrderReadDTO result = service.placeOrder(new AvailableCarOrderPlaceDTO(carId));

        // Assert
        assertThat(result).isEqualTo(dto);
        verify(orderRepository).save(any(AvailableCarOrder.class));
        verify(userSynchronizer).synchronizeUser();
    }

    @Test
    void placeOrder_throwsObjectNotFound_whenCarNotFound() {
        // Arrange
        UUID carId = UUID.randomUUID();
        when(carRepository.getById(carId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ObjectNotFoundException.class,
                () -> service.placeOrder(new AvailableCarOrderPlaceDTO(carId)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void placeOrder_throwsNoDealershipManager_whenNoManagersExist() {
        // Arrange
        UUID carId = UUID.randomUUID();
        UUID authId = UUID.randomUUID();
        Car car = mock(Car.class);
        Client client = new Client(UUID.randomUUID(), new Account());

        when(carRepository.getById(carId)).thenReturn(Optional.of(car));
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(authId);
        when(authentificationRepository.getClientByAuthentificationId(authId)).thenReturn(Optional.of(client));
        when(managerRepository.getAll()).thenReturn(List.of());

        // Act & Assert
        assertThrows(NoDealershipManagerException.class,
                () -> service.placeOrder(new AvailableCarOrderPlaceDTO(carId)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void approveOrder_success_approvesOrderAndReturnsDto() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        UUID authId = UUID.randomUUID();
        DealershipManager manager = new DealershipManager(UUID.randomUUID());
        AvailableCarOrder order = mock(AvailableCarOrder.class);
        AvailableCarOrder savedOrder = mock(AvailableCarOrder.class);
        AvailableCarOrderReadDTO dto = mock(AvailableCarOrderReadDTO.class);

        when(orderRepository.getById(orderId)).thenReturn(Optional.of(order));
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(authId);
        when(authentificationRepository.getDealershipManagerByAuthentificationId(authId))
                .thenReturn(Optional.of(manager));
        when(orderRepository.save(order)).thenReturn(savedOrder);
        when(mapper.toDto(savedOrder)).thenReturn(dto);

        // Act
        AvailableCarOrderReadDTO result = service.approveOrder(new OrderManagerActionDTO(orderId));

        // Assert
        assertThat(result).isEqualTo(dto);
        verify(order).approve(manager);
        verify(orderRepository).save(order);
    }

    @Test
    void approveOrder_throwsObjectNotFound_whenOrderNotFound() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        when(orderRepository.getById(orderId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ObjectNotFoundException.class,
                () -> service.approveOrder(new OrderManagerActionDTO(orderId)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void payOrder_success_savesOrderAndPublishesOrderSentForApprovalEvent() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        UUID authId = UUID.randomUUID();
        UUID carId = UUID.randomUUID();
        AvailableCarOrder order = mock(AvailableCarOrder.class);
        AvailableCarOrder savedOrder = mock(AvailableCarOrder.class);
        Car car = mock(Car.class);
        Client client = new Client(UUID.randomUUID(), new Account());

        when(car.id()).thenReturn(carId);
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

        ArgumentCaptor<AvailableCarOrderSentForApprovalEvent> captor = ArgumentCaptor.forClass(AvailableCarOrderSentForApprovalEvent.class);
        verify(eventService).save(eq("available-car-order-sent-for-approval"), captor.capture());
        assertThat(captor.getValue().orderId()).isEqualTo(orderId);
        assertThat(captor.getValue().carId()).isEqualTo(carId);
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
}
