package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kirillvodu.orders.application.abstactions.repositories.AuthentificationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarOrderRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.DealershipManagerRepository;
import ru.kirillvodu.orders.application.abstactions.security.CurrentUserProvider;
import ru.kirillvodu.orders.application.abstactions.security.UserSynchronizer;
import ru.kirillvodu.orders.application.abstactions.storage.EventService;
import ru.kirillvodu.orders.application.abstactions.storage.events.AvailableCarOrderSentForApprovalEvent;
import ru.kirillvodu.orders.application.contracts.DTO.create.AvailableCarOrderCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderClientActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderManagerActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.place.AvailableCarOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.AvailableCarOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.AvailableCarOrderUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.AuthenticationException;
import ru.kirillvodu.orders.application.exceptions.NoDealershipManagerException;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.AvailableCarOrderMapper;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrder;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class AvailableCarOrderService {
    private final AvailableCarOrderRepository orderRepository;
    private final AvailableCarRepository carRepository;
    private final DealershipManagerRepository managerRepository;
    private final AuthentificationRepository authentificationRepository;
    private final CurrentUserProvider currentUserProvider;
    private final AvailableCarOrderMapper mapper;
    private final UserSynchronizer userSynchronizer;
    private final EventService eventService;

    public AvailableCarOrderService(AvailableCarOrderRepository orderRepository,
                                    AvailableCarRepository carRepository,
                                    DealershipManagerRepository managerRepository,
                                    AuthentificationRepository authentificationRepository,
                                    CurrentUserProvider currentUserProvider,
                                    AvailableCarOrderMapper mapper,
                                    UserSynchronizer userSynchronizer,
                                    EventService eventService) {
        this.orderRepository = orderRepository;
        this.carRepository = carRepository;
        this.managerRepository = managerRepository;
        this.authentificationRepository = authentificationRepository;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
        this.userSynchronizer = userSynchronizer;
        this.eventService = eventService;
    }

    public List<AvailableCarOrderReadDTO> getAll() {
        return mapper.toDtoList(orderRepository.getAll());
    }

    public AvailableCarOrderReadDTO getById(UUID id) {
        return orderRepository.getById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", id));
    }

    public List<AvailableCarOrderReadDTO> getCurrentClientOrders() {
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

    public AvailableCarOrderReadDTO create(AvailableCarOrderCreateDTO request) {
        return mapper.toDto(orderRepository.save(mapper.toDomain(request)));
    }

    public AvailableCarOrderReadDTO save(AvailableCarOrderUpdateDTO request) {
        return mapper.toDto(orderRepository.save(mapper.toDomain(request)));
    }

    public AvailableCarOrderReadDTO placeOrder(AvailableCarOrderPlaceDTO request) {
        var car = carRepository.getById(request.carId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car", request.carId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var client = authentificationRepository.getClientByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.ClientNotFound(authId));
        List<DealershipManager> managers = managerRepository.getAll();

        if (managers.isEmpty()) {
            throw NoDealershipManagerException.placingCarOrder();
        }

        DealershipManager manager = managers.get(new Random().nextInt(managers.size()));
        AvailableCarOrder order = new AvailableCarOrder(client, car, manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public AvailableCarOrderReadDTO approveOrder(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.approve(manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public AvailableCarOrderReadDTO cancelOrderByManager(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.cancel(manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public AvailableCarOrderReadDTO cancelOrderByClient(OrderClientActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var client = authentificationRepository.getClientByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.ClientNotFound(authId));
        order.cancel(client);
        return mapper.toDto(orderRepository.save(order));
    }

    @Transactional
    public AvailableCarOrderReadDTO payOrder(OrderClientActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var client = authentificationRepository.getClientByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.ClientNotFound(authId));
        order.pay(client);
        AvailableCarOrder saved = orderRepository.save(order);
        eventService.save("available-car-order-sent-for-approval",
                new AvailableCarOrderSentForApprovalEvent(saved.getId(), saved.getCar().id()));
        return mapper.toDto(saved);
    }

    public AvailableCarOrderReadDTO prepareOrderForIssuing(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.prepareForIssuing(manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public AvailableCarOrderReadDTO requestOrderPayment(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.requestPayment(manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public AvailableCarOrderReadDTO completeOrder(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.complete(manager);
        return mapper.toDto(orderRepository.save(order));
    }
}