package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kirillvodu.orders.application.abstactions.repositories.AuthentificationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.BasicConfigurationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.CustomCarOrderRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.DealershipManagerRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.*;
import ru.kirillvodu.orders.application.abstactions.security.CurrentUserProvider;
import ru.kirillvodu.orders.application.abstactions.security.UserSynchronizer;
import ru.kirillvodu.orders.application.abstactions.storage.EventService;
import ru.kirillvodu.orders.application.contracts.DTO.create.CustomCarOrderCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderClientActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderManagerActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.place.CustomCarOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CustomCarOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.CustomCarOrderUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.AuthenticationException;
import ru.kirillvodu.orders.application.exceptions.NoDealershipManagerException;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.CustomCarOrderMapper;
import ru.kirillvodu.orders.domain.car.CarBuilder;
import ru.kirillvodu.orders.domain.car.abstactions.CarConfiguration;
import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrder;
import ru.kirillvodu.orders.domain.users.DealershipManager;
import ru.kirillvodu.orders.application.abstactions.storage.events.CustomCarOrderSentForApprovalEvent;
import ru.kirillvodu.orders.application.abstactions.storage.events.SentForNodesCheckingEvent;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class CustomCarOrderService {
    private final CustomCarOrderRepository orderRepository;
    private final BodyworkRepository bodyworkRepository;
    private final EngineRepository engineRepository;
    private final InteriorRepository interiorRepository;
    private final SteeringWheelRepository steeringWheelRepository;
    private final TransmissionRepository transmissionRepository;
    private final WheelsRepository wheelsRepository;
    private final DealershipManagerRepository managerRepository;
    private final BasicConfigurationRepository basicConfigurationRepository;
    private final AuthentificationRepository authentificationRepository;
    private final CurrentUserProvider currentUserProvider;
    private final CustomCarOrderMapper mapper;
    private final UserSynchronizer userSynchronizer;
    private final EventService eventService;
    private CarBuilder carBuilder;

    public CustomCarOrderService(CustomCarOrderRepository orderRepository,
                                 BodyworkRepository bodyworkRepository,
                                 EngineRepository engineRepository,
                                 InteriorRepository interiorRepository,
                                 SteeringWheelRepository steeringWheelRepository,
                                 TransmissionRepository transmissionRepository,
                                 WheelsRepository wheelsRepository,
                                 DealershipManagerRepository managerRepository,
                                 BasicConfigurationRepository basicConfigurationRepository,
                                 AuthentificationRepository authentificationRepository,
                                 CurrentUserProvider currentUserProvider,
                                 CustomCarOrderMapper mapper,
                                 UserSynchronizer userSynchronizer,
                                 EventService eventService) {
        this.orderRepository = orderRepository;
        this.bodyworkRepository = bodyworkRepository;
        this.engineRepository = engineRepository;
        this.interiorRepository = interiorRepository;
        this.steeringWheelRepository = steeringWheelRepository;
        this.transmissionRepository = transmissionRepository;
        this.wheelsRepository = wheelsRepository;
        this.managerRepository = managerRepository;
        this.basicConfigurationRepository = basicConfigurationRepository;
        this.authentificationRepository = authentificationRepository;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
        this.userSynchronizer = userSynchronizer;
        this.eventService = eventService;
        this.carBuilder = new CarBuilder();
    }

    public List<CustomCarOrderReadDTO> getAll() {
        return mapper.toDtoList(orderRepository.getAll());
    }

    public CustomCarOrderReadDTO getById(UUID id) {
        return orderRepository.getById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", id));
    }

    public List<CustomCarOrderReadDTO> getCurrentClientOrders() {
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

    public CustomCarOrderReadDTO create(CustomCarOrderCreateDTO request) {
        return mapper.toDto(orderRepository.save(mapper.toDomain(request)));
    }

    public CustomCarOrderReadDTO save(CustomCarOrderUpdateDTO request) {
        return mapper.toDto(orderRepository.save(mapper.toDomain(request)));
    }

    public void withBasicConfiguration(UUID id) {
        CarConfiguration configuration = basicConfigurationRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car basic configuration", id));
        carBuilder = carBuilder.withConfiguration(configuration);
    }

    public void withColor(String color) {
        carBuilder.withColor(Color.fromString(color));
    }

    public void withEngine(UUID id) {
        carBuilder.withEngine(engineRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Engine", id)));
    }

    public void withBodywork(UUID id) {
        carBuilder.withBodywork(bodyworkRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Bodywork", id)));
    }

    public void withInterior(UUID id) {
        carBuilder.withInterior(interiorRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Interior", id)));
    }

    public void withSteeringWheel(UUID id) {
        carBuilder.withSteeringWheel(steeringWheelRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("SteeringWheel", id)));
    }

    public void withTransmission(UUID id) {
        carBuilder.withTransmission(transmissionRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Transmission", id)));
    }

    public void withWheels(UUID id) {
        carBuilder.withWheels(wheelsRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Wheels", id)));
    }

    @Transactional
    public CustomCarOrderReadDTO placeOrder(CustomCarOrderPlaceDTO request) {
        var car = carBuilder.build();
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var client = authentificationRepository.getClientByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.ClientNotFound(authId));
        List<DealershipManager> managers = managerRepository.getAll();
        if (managers.isEmpty()) {
            throw NoDealershipManagerException.placingCarOrder();
        }
        var manager = managers.get(new Random().nextInt(managers.size()));
        var order = new CustomCarOrder(client, car, manager);
        CustomCarOrder savedOrder = orderRepository.save(order);
        List<UUID> nodeIds = List.of(
                car.equipment().engine().id(),
                car.equipment().bodywork().id(),
                car.equipment().interior().id(),
                car.equipment().steeringWheel().id(),
                car.equipment().transmission().id(),
                car.equipment().wheels().id()
        );
        eventService.save("sent-for-nodes-checking",
                new SentForNodesCheckingEvent(savedOrder.getId(), nodeIds));
        return mapper.toDto(savedOrder);
    }

    public CustomCarOrderReadDTO cancelOrderByManager(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.cancel(manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public CustomCarOrderReadDTO cancelOrderByClient(OrderClientActionDTO request) {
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
    public CustomCarOrderReadDTO payOrder(OrderClientActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var client = authentificationRepository.getClientByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.ClientNotFound(authId));
        order.pay(client);
        CustomCarOrder saved = orderRepository.save(order);
        List<UUID> nodeIds = List.of(
                saved.getCar().equipment().engine().id(),
                saved.getCar().equipment().bodywork().id(),
                saved.getCar().equipment().interior().id(),
                saved.getCar().equipment().steeringWheel().id(),
                saved.getCar().equipment().transmission().id(),
                saved.getCar().equipment().wheels().id()
        );
        eventService.save("custom-car-order-sent-for-approval",
                new CustomCarOrderSentForApprovalEvent(saved.getId(), nodeIds));
        return mapper.toDto(saved);
    }

    public CustomCarOrderReadDTO prepareOrderForIssuing(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.prepareForIssuing(manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public CustomCarOrderReadDTO requestOrderPayment(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.requestPayment(manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public CustomCarOrderReadDTO completeOrder(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.complete(manager);
        return mapper.toDto(orderRepository.save(order));
    }

    public CustomCarOrderReadDTO requestOrderDelivery(OrderManagerActionDTO request) {
        var order = orderRepository.getById(request.orderId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Order", request.orderId()));
        UUID authId = currentUserProvider.getCurrentUserAuthentificationId();
        userSynchronizer.synchronizeUser();
        var manager = authentificationRepository.getDealershipManagerByAuthentificationId(authId)
                .orElseThrow(() -> AuthenticationException.DealershipManagerNotFound(authId));
        order.requestDelivery(manager);
        return mapper.toDto(orderRepository.save(order));
    }
}
