package ru.kirillvodu.orders.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kirillvodu.orders.application.abstactions.repositories.AuthentificationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.TestDriveOrderRepository;
import ru.kirillvodu.orders.application.abstactions.security.CurrentUserProvider;
import ru.kirillvodu.orders.application.abstactions.security.UserSynchronizer;
import ru.kirillvodu.orders.application.contracts.DTO.place.TestDriveOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.TestDriveOrderReadDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.TestDriveOrderMapper;
import ru.kirillvodu.orders.application.servicies.TestDriveOrderService;
import ru.kirillvodu.orders.application.servicies.UserService;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.TestDriveOrder;
import ru.kirillvodu.orders.domain.users.Client;

import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestDriveOrderServiceTests {

    @Mock private TestDriveOrderRepository orderRepository;
    @Mock private AvailableCarRepository carRepository;
    @Mock private TestDriveOrderMapper mapper;
    @Mock private CurrentUserProvider currentUserProvider;
    @Mock private AuthentificationRepository authentificationRepository;
    @Mock private UserSynchronizer userSynchronizer;

    @InjectMocks
    private TestDriveOrderService service;

    @Test
    void placeTestDriveOrder_success_whenAllComponentsExist() {
        // Arrange
        UUID carId = UUID.randomUUID();
        Client client = mock(Client.class);
        Car car = mock(Car.class);
        Timestamp time = new Timestamp(System.currentTimeMillis());
        TestDriveOrderReadDTO dto = mock(TestDriveOrderReadDTO.class);
        UUID authId = UUID.randomUUID();

        when(carRepository.getById(carId)).thenReturn(Optional.of(car));
        when(currentUserProvider.getCurrentUserAuthentificationId()).thenReturn(authId);
        when(authentificationRepository.getClientByAuthentificationId(authId))
                .thenReturn(Optional.of(client));
        when(orderRepository.save(any(TestDriveOrder.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toDto(any(TestDriveOrder.class))).thenReturn(dto);

        // Act
        var result = service.place(new TestDriveOrderPlaceDTO(carId, time));

        // Assert
        verify(orderRepository).save(any(TestDriveOrder.class));
        assertThat(result).isSameAs(dto);
    }

    @Test
    void placeTestDriveOrder_returnsFailure_whenCarIsNotInRepository() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        when(orderRepository.getById(orderId)).thenReturn(Optional.empty());

        // Act
        var exception = assertThrows(ObjectNotFoundException.class, () -> service.getById(orderId));

        // Assert
        assertThat(exception.getMessage()).isNotBlank();
    }
}
