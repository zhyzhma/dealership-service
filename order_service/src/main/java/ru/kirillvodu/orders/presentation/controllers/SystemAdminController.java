package ru.kirillvodu.orders.presentation.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.orders.application.abstactions.security.IdentityProvider;
import ru.kirillvodu.orders.application.contracts.DTO.create.*;
import ru.kirillvodu.orders.application.contracts.DTO.read.*;
import ru.kirillvodu.orders.application.contracts.DTO.update.*;
import ru.kirillvodu.orders.application.filters.CarFilter;
import ru.kirillvodu.orders.application.servicies.*;
import ru.kirillvodu.orders.application.servicies.equipment_nodes.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "System Admin", description = "CRUD операции всех сущностей, доступные администратору системы")
@RestController
@RequestMapping("/api/system_admin")
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
public class SystemAdminController {
    private final CarService carService;
    private final CarModelService carModelService;
    private final BasicConfigurationService basicConfigurationService;
    private final AvailableCarOrderService availableCarOrderService;
    private final CustomCarOrderService customCarOrderService;
    private final TestDriveOrderService testDriveOrderService;
    private final BodyworkService bodyworkService;
    private final EngineService engineService;
    private final InteriorService interiorService;
    private final SteeringWheelService steeringWheelService;
    private final TransmissionService transmissionService;
    private final WheelsService wheelsService;
    private final ClientService clientService;
    private final DealershipManagerService dealershipManagerService;
    private final SystemAdminService systemAdminService;
    private final IdentityProvider identityProvider;

    public SystemAdminController(CarService carService,
                                 CarModelService carModelService,
                                 BasicConfigurationService basicConfigurationService,
                                 AvailableCarOrderService availableCarOrderService,
                                 CustomCarOrderService customCarOrderService,
                                 TestDriveOrderService testDriveOrderService,
                                 BodyworkService bodyworkService,
                                 EngineService engineService,
                                 InteriorService interiorService,
                                 SteeringWheelService steeringWheelService,
                                 TransmissionService transmissionService,
                                 WheelsService wheelsService,
                                 ClientService clientService,
                                 DealershipManagerService dealershipManagerService,
                                 SystemAdminService systemAdminService,
                                 IdentityProvider identityProvider) {
        this.carService = carService;
        this.carModelService = carModelService;
        this.basicConfigurationService = basicConfigurationService;
        this.availableCarOrderService = availableCarOrderService;
        this.customCarOrderService = customCarOrderService;
        this.testDriveOrderService = testDriveOrderService;
        this.bodyworkService = bodyworkService;
        this.engineService = engineService;
        this.interiorService = interiorService;
        this.steeringWheelService = steeringWheelService;
        this.transmissionService = transmissionService;
        this.wheelsService = wheelsService;
        this.clientService = clientService;
        this.dealershipManagerService = dealershipManagerService;
        this.systemAdminService = systemAdminService;
        this.identityProvider = identityProvider;
    }
    @Operation(summary = "Список автомобилей в наличии")
    @GetMapping("/cars")
    public List<CarReadDTO> carsGetAll() {
        return carService.getAll();
    }

    @Operation(summary = "Автомобиль по id")
    @GetMapping("/cars/{id}")
    public CarReadDTO carsGetById(@PathVariable UUID id) {
        return carService.getById(id);
    }

    @Operation(summary = "Фильтр автомобилей")
    @PostMapping("/cars/filter")
    public List<CarReadDTO> carsFilter(@RequestBody CarFilter filter) {
        return carService.getByFilter(filter);
    }

    @Operation(summary = "Список моделей автомобилей")
    @GetMapping("/car-models")
    public List<CarModelReadDTO> carModelsGetAll() {
        return carModelService.getAll();
    }

    @Operation(summary = "Модель автомобиля по id")
    @GetMapping("/car-models/{id}")
    public CarModelReadDTO carModelsGetById(@PathVariable UUID id) {
        return carModelService.getById(id);
    }

    @Operation(summary = "Создать модель автомобиля")
    @PostMapping("/car-models")
    public CarModelReadDTO carModelsCreate(@RequestBody CarModelCreateDTO request) {
        return carModelService.create(request);
    }

    @Operation(summary = "Обновить модель автомобиля")
    @PutMapping("/car-models")
    public CarModelReadDTO carModelsUpdate(@RequestBody CarModelUpdateDTO request) {
        return carModelService.save(request);
    }

    @Operation(summary = "Удалить модель автомобиля по id")
    @DeleteMapping("/car-models/{id}")
    public void carModelsDelete(@PathVariable UUID id) {
        carModelService.deleteById(id);
    }

    @Operation(summary = "Удалить все модели автомобилей")
    @DeleteMapping("/car-models")
    public void carModelsDeleteAll() {
        carModelService.deleteAll();
    }
    @Operation(summary = "Список базовых конфигураций")
    @GetMapping("/basic-configurations")
    public List<CarConfigurationReadDTO> basicConfigurationsGetAll() {
        return basicConfigurationService.getAll();
    }

    @Operation(summary = "Базовая конфигурация по id")
    @GetMapping("/basic-configurations/{id}")
    public CarConfigurationReadDTO basicConfigurationsGetById(@PathVariable UUID id) {
        return basicConfigurationService.getById(id);
    }

    @Operation(summary = "Создать базовую конфигурацию")
    @PostMapping("/basic-configurations")
    public CarConfigurationReadDTO basicConfigurationsCreate(@RequestBody CarConfigurationCreateDTO request) {
        return basicConfigurationService.create(request);
    }

    @Operation(summary = "Обновить базовую конфигурацию")
    @PutMapping("/basic-configurations")
    public CarConfigurationReadDTO basicConfigurationsUpdate(@RequestBody CarConfigurationUpdateDTO request) {
        return basicConfigurationService.save(request);
    }

    @Operation(summary = "Удалить базовую конфигурацию по id")
    @DeleteMapping("/basic-configurations/{id}")
    public void basicConfigurationsDelete(@PathVariable UUID id) {
        basicConfigurationService.deleteById(id);
    }

    @Operation(summary = "Удалить все базовые конфигурации")
    @DeleteMapping("/basic-configurations")
    public void basicConfigurationsDeleteAll() {
        basicConfigurationService.deleteAll();
    }
    @Operation(summary = "Список заказов на автомобили в наличии")
    @GetMapping("/available-car-orders")
    public List<AvailableCarOrderReadDTO> availableCarOrdersGetAll() {
        return availableCarOrderService.getAll();
    }

    @Operation(summary = "Заказ на автомобиль в наличии по id")
    @GetMapping("/available-car-orders/{id}")
    public AvailableCarOrderReadDTO availableCarOrdersGetById(@PathVariable UUID id) {
        return availableCarOrderService.getById(id);
    }

    @Operation(summary = "Создать заказ на автомобиль в наличии")
    @PostMapping("/available-car-orders")
    public AvailableCarOrderReadDTO availableCarOrdersCreate(@RequestBody AvailableCarOrderCreateDTO request) {
        return availableCarOrderService.create(request);
    }

    @Operation(summary = "Обновить заказ на автомобиль в наличии")
    @PutMapping("/available-car-orders")
    public AvailableCarOrderReadDTO availableCarOrdersUpdate(@RequestBody AvailableCarOrderUpdateDTO request) {
        return availableCarOrderService.save(request);
    }

    @Operation(summary = "Удалить заказ на автомобиль в наличии по id")
    @DeleteMapping("/available-car-orders/{id}")
    public void availableCarOrdersDelete(@PathVariable UUID id) {
        availableCarOrderService.deleteById(id);
    }

    @Operation(summary = "Удалить все заказы на автомобили в наличии")
    @DeleteMapping("/available-car-orders")
    public void availableCarOrdersDeleteAll() {
        availableCarOrderService.deleteAll();
    }
    @Operation(summary = "Список заказов на кастомные автомобили")
    @GetMapping("/custom-car-orders")
    public List<CustomCarOrderReadDTO> customCarOrdersGetAll() {
        return customCarOrderService.getAll();
    }

    @Operation(summary = "Заказ на кастомный автомобиль по id")
    @GetMapping("/custom-car-orders/{id}")
    public CustomCarOrderReadDTO customCarOrdersGetById(@PathVariable UUID id) {
        return customCarOrderService.getById(id);
    }

    @Operation(summary = "Создать заказ на кастомный автомобиль")
    @PostMapping("/custom-car-orders")
    public CustomCarOrderReadDTO customCarOrdersCreate(@RequestBody CustomCarOrderCreateDTO request) {
        return customCarOrderService.create(request);
    }

    @Operation(summary = "Обновить заказ на кастомный автомобиль")
    @PutMapping("/custom-car-orders")
    public CustomCarOrderReadDTO customCarOrdersUpdate(@RequestBody CustomCarOrderUpdateDTO request) {
        return customCarOrderService.save(request);
    }

    @Operation(summary = "Удалить заказ на кастомные автомобиль по id")
    @DeleteMapping("/custom-car-orders/{id}")
    public void customCarOrdersDelete(@PathVariable UUID id) {
        customCarOrderService.deleteById(id);
    }

    @Operation(summary = "Удалить все заказы на кастомные автомобили")
    @DeleteMapping("/custom-car-orders")
    public void customCarOrdersDeleteAll() {
        customCarOrderService.deleteAll();
    }
    @Operation(summary = "Список заказов на тест драйв")
    @GetMapping("/test-drive-orders")
    public List<TestDriveOrderReadDTO> testDriveOrdersGetAll() {
        return testDriveOrderService.getAll();
    }

    @Operation(summary = "Заказ на тест драйв по id")
    @GetMapping("/test-drive-orders/{id}")
    public TestDriveOrderReadDTO testDriveOrdersGetById(@PathVariable UUID id) {
        return testDriveOrderService.getById(id);
    }

    @Operation(summary = "Создать заказ на тест драйв")
    @PostMapping("/test-drive-orders")
    public TestDriveOrderReadDTO testDriveOrdersCreate(@RequestBody TestDriveOrderCreateDTO request) {
        return testDriveOrderService.create(request);
    }

    @Operation(summary = "Обновить заказ на тест драйв")
    @PutMapping("/test-drive-orders")
    public TestDriveOrderReadDTO testDriveOrdersSave(@RequestBody TestDriveOrderUpdateDTO request) {
        return testDriveOrderService.save(request);
    }

    @Operation(summary = "Удалить заказ на тест драйв по id")
    @DeleteMapping("/test-drive-orders/{id}")
    public void testDriveOrdersDelete(@PathVariable UUID id) {
        testDriveOrderService.deleteById(id);
    }

    @Operation(summary = "Удалить все заказы на тест драйв")
    @DeleteMapping("/test-drive-orders")
    public void testDriveOrdersDeleteAll() {
        testDriveOrderService.deleteAll();
    }
    @Operation(summary = "Просмотр списка всех кузовов")
    @GetMapping("/bodyworks")
    public List<BodyworkReadDTO> getBodyworks() {
        return bodyworkService.getAll();
    }

    @Operation(summary = "Просмотр кузова по id")
    @GetMapping("/bodyworks/{id}")
    public BodyworkReadDTO getBodyworkById(@PathVariable UUID id) {
        return bodyworkService.getById(id);
    }

    @Operation(summary = "Внести новый кузов в систему")
    @PostMapping("/bodyworks")
    public BodyworkReadDTO addBodywork(@RequestBody BodyworkCreateDTO request) {
        return bodyworkService.create(request);
    }

    @Operation(summary = "Изменить информацию о кузове")
    @PutMapping("/bodyworks")
    public BodyworkReadDTO updateBodywork(@RequestBody BodyworkUpdateDTO request) {
        return bodyworkService.save(request);
    }

    @Operation(summary = "Удалить кузов по id")
    @DeleteMapping("/bodyworks/{id}")
    public void deleteBodywork(@PathVariable UUID id) {
        bodyworkService.deleteById(id);
    }

    @Operation(summary = "Удалить все кузовы")
    @DeleteMapping("/bodyworks")
    public void deleteBodyworkAll() {
        bodyworkService.deleteAll();
    }

    @Operation(summary = "Просмотр списка всех двигателей")
    @GetMapping("/engines")
    public List<EngineReadDTO> getEngines() {
        return engineService.getAll();
    }

    @Operation(summary = "Просмотр двигателя по id")
    @GetMapping("/engines/{id}")
    public EngineReadDTO getEngineById(@PathVariable UUID id) {
        return engineService.getById(id);
    }

    @Operation(summary = "Внести новый двигатель в систему")
    @PostMapping("/engines")
    public EngineReadDTO addEngine(@RequestBody EngineCreateDTO request) {
        return engineService.create(request);
    }

    @Operation(summary = "Изменить информацию о двигателе")
    @PutMapping("/engines")
    public EngineReadDTO updateEngine(@RequestBody EngineUpdateDTO request) {
        return engineService.save(request);
    }

    @Operation(summary = "Удалить двигатель по id")
    @DeleteMapping("/engines/{id}")
    public void deleteEngine(@PathVariable UUID id) {
        engineService.deleteById(id);
    }

    @Operation(summary = "Удалить все двигатели")
    @DeleteMapping("/engines")
    public void deleteEngineAll() {
        engineService.deleteAll();
    }

    @Operation(summary = "Просмотр списка всех салонов")
    @GetMapping("/interiors")
    public List<InteriorReadDTO> getInteriors() {
        return interiorService.getAll();
    }

    @Operation(summary = "Просмотр салона по id")
    @GetMapping("/interiors/{id}")
    public InteriorReadDTO getInteriorById(@PathVariable UUID id) {
        return interiorService.getById(id);
    }

    @Operation(summary = "Внести новый салон в систему")
    @PostMapping("/interiors")
    public InteriorReadDTO addInterior(@RequestBody InteriorCreateDTO request) {
        return interiorService.create(request);
    }

    @Operation(summary = "Изменить информацию о салоне")
    @PutMapping("/interiors")
    public InteriorReadDTO updateInterior(@RequestBody InteriorUpdateDTO request) {
        return interiorService.save(request);
    }

    @Operation(summary = "Удалить салон по id")
    @DeleteMapping("/interiors/{id}")
    public void deleteInterior(@PathVariable UUID id) {
        interiorService.deleteById(id);
    }

    @Operation(summary = "Удалить все салоны")
    @DeleteMapping("/interiors")
    public void deleteInteriorAll() {
        interiorService.deleteAll();
    }

    @Operation(summary = "Просмотр списка всех рулей")
    @GetMapping("/steering-wheels")
    public List<SteeringWheelReadDTO> getSteeringWheels() {
        return steeringWheelService.getAll();
    }

    @Operation(summary = "Просмотр руля по id")
    @GetMapping("/steering-wheels/{id}")
    public SteeringWheelReadDTO getSteeringWheelById(@PathVariable UUID id) {
        return steeringWheelService.getById(id);
    }

    @Operation(summary = "Внести новый руль в систему")
    @PostMapping("/steering-wheels")
    public SteeringWheelReadDTO addSteeringWheel(@RequestBody SteeringWheelCreateDTO request) {
        return steeringWheelService.create(request);
    }

    @Operation(summary = "Изменить информацию о руле")
    @PutMapping("/steering-wheels")
    public SteeringWheelReadDTO updateSteeringWheel(@RequestBody SteeringWheelUpdateDTO request) {
        return steeringWheelService.save(request);
    }

    @Operation(summary = "Удалить руль по id")
    @DeleteMapping("/steering-wheels/{id}")
    public void deleteSteeringWheel(@PathVariable UUID id) {
        steeringWheelService.deleteById(id);
    }

    @Operation(summary = "Удалить все рули")
    @DeleteMapping("/steering-wheels")
    public void deleteSteeringWheelAll() {
        steeringWheelService.deleteAll();
    }

    @Operation(summary = "Просмотр списка всех трансмиссий")
    @GetMapping("/transmissions")
    public List<TransmissionReadDTO> getTransmissions() {
        return transmissionService.getAll();
    }

    @Operation(summary = "Просмотр трансмиссии по id")
    @GetMapping("/transmissions/{id}")
    public TransmissionReadDTO getTransmissionById(@PathVariable UUID id) {
        return transmissionService.getById(id);
    }

    @Operation(summary = "Внести новую трансмиссию в систему")
    @PostMapping("/transmissions")
    public TransmissionReadDTO addTransmission(@RequestBody TransmissionCreateDTO request) {
        return transmissionService.create(request);
    }

    @Operation(summary = "Изменить информацию о трансмиссии")
    @PutMapping("/transmissions")
    public TransmissionReadDTO updateTransmission(@RequestBody TransmissionUpdateDTO request) {
        return transmissionService.save(request);
    }

    @Operation(summary = "Удалить трансмиссию по id")
    @DeleteMapping("/transmissions/{id}")
    public void deleteTransmission(@PathVariable UUID id) {
        transmissionService.deleteById(id);
    }

    @Operation(summary = "Удалить все трансмиссии")
    @DeleteMapping("/transmissions")
    public void deleteTransmissionAll() {
        transmissionService.deleteAll();
    }

    @Operation(summary = "Просмотр списка всех колёс")
    @GetMapping("/wheels")
    public List<WheelsReadDTO> getWheels() {
        return wheelsService.getAll();
    }

    @Operation(summary = "Просмотр колёс по id")
    @GetMapping("/wheels/{id}")
    public WheelsReadDTO getWheelsById(@PathVariable UUID id) {
        return wheelsService.getById(id);
    }

    @Operation(summary = "Внести новые колёса в систему")
    @PostMapping("/wheels")
    public WheelsReadDTO addWheels(@RequestBody WheelsCreateDTO request) {
        return wheelsService.create(request);
    }

    @Operation(summary = "Изменить информацию о колёсах")
    @PutMapping("/wheels")
    public WheelsReadDTO updateWheels(@RequestBody WheelsUpdateDTO request) {
        return wheelsService.save(request);
    }

    @Operation(summary = "Удалить колёса по id")
    @DeleteMapping("/wheels/{id}")
    public void deleteWheels(@PathVariable UUID id) {
        wheelsService.deleteById(id);
    }

    @Operation(summary = "Удалить все колёса")
    @DeleteMapping("/wheels")
    public void deleteWheelsAll() {
        wheelsService.deleteAll();
    }
    @Operation(summary = "Создать пользователя")
    @GetMapping("/users")
    public String usersCreate(UserCreateDTO request) {
        return identityProvider.createUser(request.username(), request.password());
    }

    @Operation(summary = "Список всех клиентов")
    @GetMapping("/clients")
    public List<ClientReadDTO> clientsGetAll() {
        return clientService.getAll();
    }

    @Operation(summary = "Клиент по id")
    @GetMapping("/clients/{id}")
    public ClientReadDTO clientsGetById(@PathVariable UUID id) {
        return clientService.getById(id);
    }

    @Operation(summary = "Создать клиента")
    @PostMapping("/clients")
    public ClientReadDTO clientsCreate(@RequestBody ClientCreateDTO request) {
        return clientService.create(request);
    }

    @Operation(summary = "Обновить информацию о клиенте")
    @PutMapping("/clients")
    public ClientReadDTO clientsUpdate(@RequestBody ClientUpdateDTO request) {
        return clientService.update(request);
    }

    @Operation(summary = "Удалить клиента по id")
    @DeleteMapping("/clients/{id}")
    public void clientsDelete(@PathVariable UUID id) {
        clientService.deleteById(id);
    }

    @Operation(summary = "Удалить всех клиентов")
    @DeleteMapping("/clients")
    public void clientsDeleteAll() {
        clientService.deleteAll();
    }

    @Operation(summary = "Список всех менеджеров салонов")
    @GetMapping("/dealership-managers")
    public List<DealershipManagerReadDTO> dealershipManagersGetAll() {
        return dealershipManagerService.getAll();
    }

    @Operation(summary = "Менеджер салона по id")
    @GetMapping("/dealership-managers/{id}")
    public DealershipManagerReadDTO dealershipManagersGetById(@PathVariable UUID id) {
        return dealershipManagerService.getById(id);
    }

    @Operation(summary = "Создать менеджера салона")
    @PostMapping("/dealership-managers")
    public DealershipManagerReadDTO dealershipManagersCreate(@RequestBody DealershipManagerCreateDTO request) {
        return dealershipManagerService.create(request);
    }

    @Operation(summary = "Обновить информацию о менеджере салона")
    @PutMapping("/dealership-managers")
    public DealershipManagerReadDTO dealershipManagerUpdate(@RequestBody DealershipManagerUpdateDTO request) {
        return dealershipManagerService.update(request);
    }

    @Operation(summary = "Удалить менеджера салона по id")
    @DeleteMapping("/dealership-managers/{id}")
    public void dealershipManagersDelete(@PathVariable UUID id) {
        dealershipManagerService.deleteById(id);
    }

    @Operation(summary = "Удалить всех менеджеров салонов")
    @DeleteMapping("/dealership-managers")
    public void dealershipManagersDeleteAll() {
        dealershipManagerService.deleteAll();
    }

    @Operation(summary = "Список всех администраторов системы")
    @GetMapping("/system-admins")
    public List<SystemAdminReadDTO> systemAdminsGetAll() {
        return systemAdminService.getAll();
    }

    @Operation(summary = "Администратор системы по id")
    @GetMapping("/system-admins/{id}")
    public SystemAdminReadDTO systemAdminsGetById(@PathVariable UUID id) {
        return systemAdminService.getById(id);
    }

    @Operation(summary = "Создать администратора системы")
    @PostMapping("/system-admins")
    public SystemAdminReadDTO systemAdminsCreate(@RequestBody SystemAdminCreateDTO request) {
        return systemAdminService.create(request);
    }

    @Operation(summary = "Обновить информацию об администраторе системы")
    @PutMapping("/system-admins")
    public SystemAdminReadDTO systemAdminsUpdate(@RequestBody SystemAdminUpdateDTO request) {
        return systemAdminService.update(request);
    }

    @Operation(summary = "Удалить администратора системы по id")
    @DeleteMapping("/system-admins/{id}")
    public void systemAdminsDelete(@PathVariable UUID id) {
        systemAdminService.deleteById(id);
    }

    @Operation(summary = "Удалить всех администраторов системы")
    @DeleteMapping("/system-admins")
    public void systemAdminsDeleteAll() {
        systemAdminService.deleteAll();
    }
}
