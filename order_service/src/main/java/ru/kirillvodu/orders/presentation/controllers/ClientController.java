package ru.kirillvodu.orders.presentation.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderClientActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.place.AvailableCarOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.place.CustomCarOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.place.TestDriveOrderPlaceDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.AvailableCarOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CustomCarOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.TestDriveOrderReadDTO;
import ru.kirillvodu.orders.application.servicies.AvailableCarOrderService;
import ru.kirillvodu.orders.application.servicies.CarService;
import ru.kirillvodu.orders.application.servicies.CustomCarOrderService;
import ru.kirillvodu.orders.application.servicies.TestDriveOrderService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Client", description = "Действия, доступные клиентам")
@RestController
@RequestMapping("/api/client")
@PreAuthorize("hasRole('CLIENT')")
public class ClientController {

    private final AvailableCarOrderService availableCarOrderService;
    private final CustomCarOrderService customCarOrderService;
    private final TestDriveOrderService testDriveOrderService;
    private final CarService carService;

    public ClientController(AvailableCarOrderService availableCarOrderService,
                            CustomCarOrderService customCarOrderService,
                            TestDriveOrderService testDriveOrderService,
                            CarService carService) {
        this.availableCarOrderService = availableCarOrderService;
        this.customCarOrderService = customCarOrderService;
        this.testDriveOrderService = testDriveOrderService;
        this.carService = carService;
    }

    @Operation(summary = "Посмотреть доступный автомобиль по id")
    @GetMapping("/availbable-cars/get-by-id")
    public CarReadDTO getCarById(@RequestParam UUID id) {
        return carService.getById(id);
    }

    @Operation(summary = "Посмотреть свои заказы на автомобили в наличии")
    @GetMapping("/available-car-orders")
    public List<AvailableCarOrderReadDTO> getAvailableCarOrders() {
        return availableCarOrderService.getCurrentClientOrders();
    }

    @Operation(summary = "Оформить заказ на автомобиль в наличии")
    @PostMapping("/available-car-orders/place")
    public AvailableCarOrderReadDTO placeAvailableCarOrder(@RequestBody AvailableCarOrderPlaceDTO request) {
        return availableCarOrderService.placeOrder(request);
    }

    @Operation(summary = "Оплатить заказ на автомобиль в наличии")
    @PostMapping("/available-car-orders/pay")
    @PreAuthorize("@orderAuthenticator.availableCarOrderBelongsToClient(#request.orderId)")
    public AvailableCarOrderReadDTO payAvailableCarOrder(@RequestBody OrderClientActionDTO request) {
        return availableCarOrderService.payOrder(request);
    }

    @Operation(summary = "Отменить заказ на автомобиль в наличии")
    @PreAuthorize("@orderAuthenticator.availableCarOrderBelongsToClient(#request.orderId)")
    @PostMapping("/available-car-orders/cancel")
    public AvailableCarOrderReadDTO cancelAvailableCarOrder(@RequestBody OrderClientActionDTO request) {
        return availableCarOrderService.cancelOrderByClient(request);
    }

    @Operation(summary = "Посмотреть свои заказы на кастомные автомобили")
    @GetMapping("/custom-car-orders")
    public List<CustomCarOrderReadDTO> getCustomCarOrders() {
        return customCarOrderService.getCurrentClientOrders();
    }

    @Operation(summary = "Выбрать базовую комплектацию для кастомного заказа (модель уже задана конфигурацией)")
    @PostMapping("/custom-car-orders/with-configuration")
    public void withBasicConfiguration(@RequestParam UUID basicConfigurationId) {
        customCarOrderService.withBasicConfiguration(basicConfigurationId);
    }

    @Operation(summary = "Установить цвет для кастомного автомобиля")
    @PostMapping("/custom-car-orders/with-color")
    public void withColor(@RequestParam String color) {
        customCarOrderService.withColor(color);
    }

    @Operation(summary = "Установить двигатель для кастомного автомобиля")
    @PostMapping("/custom-car-orders/with-engine")
    public void withEngine(@RequestParam UUID id) {
        customCarOrderService.withEngine(id);
    }

    @Operation(summary = "Установить кузов для кастомного автомобиля")
    @PostMapping("/custom-car-orders/with-bodywork")
    public void withBodywork(@RequestParam UUID id) {
        customCarOrderService.withBodywork(id);
    }

    @Operation(summary = "Установить салон для кастомного автомобиля")
    @PostMapping("/custom-car-orders/with-interior")
    public void withInterior(@RequestParam UUID id) {
        customCarOrderService.withInterior(id);
    }

    @Operation(summary = "Установить руль для кастомного автомобиля")
    @PostMapping("/custom-car-orders/with-steering-wheel")
    public void withSteeringWheel(@RequestParam UUID id) {
        customCarOrderService.withSteeringWheel(id);
    }

    @Operation(summary = "Установить трансмиссию для кастомного автомобиля")
    @PostMapping("/custom-car-orders/with-transmission")
    public void withTransmission(@RequestParam UUID id) {
        customCarOrderService.withTransmission(id);
    }

    @Operation(summary = "Установить колёса для кастомного автомобиля")
    @PostMapping("/custom-car-orders/with-wheels")
    public void withWheels(@RequestParam UUID id) {
        customCarOrderService.withWheels(id);
    }

    @Operation(summary = "Оформить заказ на кастомный автомобиль с выбранной комплектацией")
    @PostMapping("/custom-car-orders/place")
    public CustomCarOrderReadDTO placeCustomCarOrder(@RequestBody CustomCarOrderPlaceDTO request) {
        return customCarOrderService.placeOrder(request);
    }

    @Operation(summary = "Оплатить кастомный заказ")
    @PostMapping("/custom-car-orders/pay")
    @PreAuthorize("@orderAuthenticator.customCarOrderBelongsToClient(#request.orderId)")
    public CustomCarOrderReadDTO payCustomCarOrder(@RequestBody OrderClientActionDTO request) {
        return customCarOrderService.payOrder(request);
    }

    @Operation(summary = "Отменить кастомный заказ")
    @PostMapping("/custom-car-orders/cancel")
    @PreAuthorize("@orderAuthenticator.customCarOrderBelongsToClient(#request.orderId)")
    public CustomCarOrderReadDTO cancelCustomCarOrder(@RequestBody OrderClientActionDTO request) {
        return customCarOrderService.cancelOrderByClient(request);
    }

    @Operation(summary = "Посмотреть свои заказы на тест-драйв автомобиля")
    @GetMapping("/test-drive-orders")
    public List<TestDriveOrderReadDTO> getTestDriveOrders() {
        return testDriveOrderService.getCurrentClientOrders();
    }

    @Operation(summary = "Записаться на тест-драйв автомобиля")
    @PostMapping("/test-drive-orders/place")
    public TestDriveOrderReadDTO placeTestDriveOrder(@RequestBody TestDriveOrderPlaceDTO request) {
        return testDriveOrderService.place(request);
    }
}
