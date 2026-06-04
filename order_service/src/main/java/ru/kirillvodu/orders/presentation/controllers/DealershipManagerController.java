package ru.kirillvodu.orders.presentation.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.orders.application.contracts.DTO.create.TestDriveOrderCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.order_action.OrderManagerActionDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.AvailableCarOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CustomCarOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.TestDriveOrderReadDTO;
import ru.kirillvodu.orders.application.servicies.AvailableCarOrderService;
import ru.kirillvodu.orders.application.servicies.CustomCarOrderService;
import ru.kirillvodu.orders.application.servicies.TestDriveOrderService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Dealership Manager", description = "Действия, доступные менеджерам автосалона")
@RestController
@RequestMapping("/api/manager")
@PreAuthorize("hasRole('DEALERSHIP_MANAGER')")
public class DealershipManagerController {

    private final AvailableCarOrderService availableCarOrderService;
    private final CustomCarOrderService customCarOrderService;
    private final TestDriveOrderService testDriveOrderService;

    public DealershipManagerController(AvailableCarOrderService availableCarOrderService,
                                       CustomCarOrderService customCarOrderService,
                                       TestDriveOrderService testDriveOrderService) {
        this.availableCarOrderService = availableCarOrderService;
        this.customCarOrderService = customCarOrderService;
        this.testDriveOrderService = testDriveOrderService;
    }

    @Operation(summary = "Просмотр всех заказов на покупку автомобилей в наличии")
    @GetMapping("/available-car-orders")
    public List<AvailableCarOrderReadDTO> getAvailableCarOrders() {
        return availableCarOrderService.getAll();
    }

    @Operation(summary = "Просмотр заказа на автомобиль в наличии по id")
    @GetMapping("/available-car-orders/{id}")
    public AvailableCarOrderReadDTO getAvailableCarOrder(@PathVariable UUID id) {
        return availableCarOrderService.getById(id);
    }

    @Operation(summary = "Подтвердить заказ на автомобиль в наличии")
    @PostMapping("/available-car-orders/approve")
    public AvailableCarOrderReadDTO approveAvailableCarOrder(@RequestBody OrderManagerActionDTO request) {
        return availableCarOrderService.approveOrder(request);
    }

    @Operation(summary = "Отклонить заказ на автомобиль в наличии")
    @PostMapping("/available-car-orders/cancel")
    public AvailableCarOrderReadDTO cancelAvailableCarOrder(@RequestBody OrderManagerActionDTO request) {
        return availableCarOrderService.cancelOrderByManager(request);
    }

    @Operation(summary = "Запросить оплату по заказу на автомобиль в наличии")
    @PostMapping("/available-car-orders/request-payment")
    public AvailableCarOrderReadDTO requestPaymentAvailableCar(@RequestBody OrderManagerActionDTO request) {
        return availableCarOrderService.requestOrderPayment(request);
    }

    @Operation(summary = "Подготовить автомобиль к выдаче по заказу")
    @PostMapping("/available-car-orders/prepare-for-issuing")
    public AvailableCarOrderReadDTO prepareForIssuingAvailableCar(@RequestBody OrderManagerActionDTO request) {
        return availableCarOrderService.prepareOrderForIssuing(request);
    }

    @Operation(summary = "Завершить заказ на автомобиль в наличии (выдача клиенту)")
    @PostMapping("/available-car-orders/complete")
    public AvailableCarOrderReadDTO completeAvailableCarOrder(@RequestBody OrderManagerActionDTO request) {
        return availableCarOrderService.completeOrder(request);
    }

    @Operation(summary = "Просмотр всех заказов на покупку автомобилей с определённой комплектацией")
    @GetMapping("/custom-car-orders")
    public List<CustomCarOrderReadDTO> getCustomCarOrders() {
        return customCarOrderService.getAll();
    }

    @Operation(summary = "Просмотр кастомного заказа по id")
    @GetMapping("/custom-car-orders/{id}")
    public CustomCarOrderReadDTO getCustomCarOrder(@PathVariable UUID id) {
        return customCarOrderService.getById(id);
    }

    @Operation(summary = "Отклонить кастомный заказ")
    @PostMapping("/custom-car-orders/cancel")
    public CustomCarOrderReadDTO cancelCustomCarOrder(@RequestBody OrderManagerActionDTO request) {
        return customCarOrderService.cancelOrderByManager(request);
    }

    @Operation(summary = "Запросить оплату по кастомному заказу")
    @PostMapping("/custom-car-orders/request-payment")
    public CustomCarOrderReadDTO requestPaymentCustomCar(@RequestBody OrderManagerActionDTO request) {
        return customCarOrderService.requestOrderPayment(request);
    }

    @Operation(summary = "Запросить доставку по кастомному заказу")
    @PostMapping("/custom-car-orders/request-delivery")
    public CustomCarOrderReadDTO requestDeliveryCustomCar(@RequestBody OrderManagerActionDTO request) {
        return customCarOrderService.requestOrderDelivery(request);
    }

    @Operation(summary = "Подготовить кастомный автомобиль к выдаче")
    @PostMapping("/custom-car-orders/prepare-for-issuing")
    public CustomCarOrderReadDTO prepareForIssuingCustomCar(@RequestBody OrderManagerActionDTO request) {
        return customCarOrderService.prepareOrderForIssuing(request);
    }

    @Operation(summary = "Завершить кастомный заказ (выдача клиенту)")
    @PostMapping("/custom-car-orders/complete")
    public CustomCarOrderReadDTO completeCustomCarOrder(@RequestBody OrderManagerActionDTO request) {
        return customCarOrderService.completeOrder(request);
    }

    @Operation(summary = "Добавить автомобиль в список для тест-драйва")
    @PostMapping("/test-drive-cars")
    public TestDriveOrderReadDTO addCarForTestDrive(@RequestBody TestDriveOrderCreateDTO request) {
        return testDriveOrderService.create(request);
    }

    @Operation(summary = "Удалить автомобиль из списка для тест-драйва")
    @DeleteMapping("/test-drive-cars/{id}")
    public void removeCarFromTestDrive(@PathVariable UUID id) {
        testDriveOrderService.deleteById(id);
    }

    @Operation(summary = "Просмотр всех заявок на тест-драйв")
    @GetMapping("/test-drive-orders")
    public List<TestDriveOrderReadDTO> getTestDriveOrders() {
        return testDriveOrderService.getAll();
    }

    @Operation(summary = "Просмотр заявки на тест-драйв по id")
    @GetMapping("/test-drive-orders/{id}")
    public TestDriveOrderReadDTO getTestDriveOrder(@PathVariable UUID id) {
        return testDriveOrderService.getById(id);
    }
}