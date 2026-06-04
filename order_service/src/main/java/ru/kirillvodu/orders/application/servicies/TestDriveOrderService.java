package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.AuthentificationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.TestDriveOrderRepository;
import ru.kirillvodu.orders.application.abstactions.security.CurrentUserProvider;
import ru.kirillvodu.orders.application.abstactions.security.UserSynchronizer;
import ru.kirillvodu.orders.application.contracts.DTO.create.TestDriveOrderCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.place.TestDriveOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.TestDriveOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.TestDriveOrderUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.AuthenticationException;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.TestDriveOrderMapper;
import ru.kirillvodu.orders.domain.orders.TestDriveOrder;

import java.util.List;
import java.util.UUID;

@Service
public class TestDriveOrderService {
    private final TestDriveOrderRepository orderRepository;
    private final TestDriveOrderMapper mapper;
    private final CurrentUserProvider currentUserProvider;
    private final AvailableCarRepository carRepository;
    private final AuthentificationRepository authentificationRepository;
    private final UserSynchronizer userSynchronizer;

    public TestDriveOrderService(TestDriveOrderRepository orderRepository,
                                 TestDriveOrderMapper mapper,
                                 CurrentUserProvider currentUserProvider,
                                 AvailableCarRepository carRepository,
                                 AuthentificationRepository authentificationRepository,
                                 UserSynchronizer userSynchronizer) {
        this.orderRepository = orderRepository;
        this.mapper = mapper;
        this.currentUserProvider = currentUserProvider;
        this.carRepository = carRepository;
        this.authentificationRepository = authentificationRepository;
        this.userSynchronizer = userSynchronizer;
    }

    public List<TestDriveOrderReadDTO> getAll() {
        return mapper.toDtoList(orderRepository.getAll());
    }

    public TestDriveOrderReadDTO getById(UUID id) {
        return orderRepository.getById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("TestDriveOrder", id));
    }

    public List<TestDriveOrderReadDTO> getCurrentClientOrders() {
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var client = authentificationRepository.getClientByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.ClientNotFound(authId));
        return mapper.toDtoList(orderRepository.getByClientId(client.id()));
    }

    public void deleteById(UUID id) {
        orderRepository.deleteById(id);
    }

    public void deleteAll() {
        orderRepository.deleteAll();
    }

    public TestDriveOrderReadDTO create(TestDriveOrderCreateDTO request) {
        return mapper.toDto(orderRepository.save(mapper.toDomain(request)));
    }

    public TestDriveOrderReadDTO save(TestDriveOrderUpdateDTO request) {
        return mapper.toDto(orderRepository.save(mapper.toDomain(request)));
    }

    public TestDriveOrderReadDTO place(TestDriveOrderPlaceDTO request) {
        var car = carRepository.getById(request.carId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car", request.carId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var client = authentificationRepository.getClientByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.ClientNotFound(authId));
        TestDriveOrder order = TestDriveOrder.create(client, car, request.startTime());

        return mapper.toDto(orderRepository.save(order));
    }
}
