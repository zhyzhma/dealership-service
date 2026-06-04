package ru.kirillvodu.storage.presentation.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.storage.application.contracts.DTO.create.CarCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.create.EquipmentNodeQuantityCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.AssemblyOrderReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.EquipmentNodeQuantityReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.CarUpdateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.EquipmentNodeQuantityUpdateDTO;
import ru.kirillvodu.storage.application.servicies.AssemblyOrderService;
import ru.kirillvodu.storage.application.servicies.AvailableEquipmentNodeService;
import ru.kirillvodu.storage.application.servicies.CarService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Storage Admin", description = "Действия, доступные администраторам склада")
@RestController
@RequestMapping("/api/storage-admin")
@PreAuthorize("hasRole('STORAGE_ADMIN')")
public class StorageAdminController {

    private final AvailableEquipmentNodeService availableEquipmentNodeService;
    private final AssemblyOrderService assemblyOrderService;
    private final CarService carService;

    public StorageAdminController(AvailableEquipmentNodeService availableEquipmentNodeService,
                                  AssemblyOrderService assemblyOrderService,
                                  CarService carService) {
        this.availableEquipmentNodeService = availableEquipmentNodeService;
        this.assemblyOrderService = assemblyOrderService;
        this.carService = carService;
    }

    @Operation(summary = "Просмотр доступных запчастей на складе")
    @GetMapping("/available-equipment")
    public List<EquipmentNodeQuantityReadDTO> getAvailableEquipment() {
        return availableEquipmentNodeService.getAll();
    }

    @Operation(summary = "Просмотр запчасти по id")
    @GetMapping("/available-equipment/{id}")
    public EquipmentNodeQuantityReadDTO getAvailableEquipmentById(@PathVariable UUID id) {
        return availableEquipmentNodeService.getById(id);
    }

    @Operation(summary = "Добавить запчасть на склад")
    @PostMapping("/available-equipment")
    public EquipmentNodeQuantityReadDTO addAvailableEquipment(@RequestBody EquipmentNodeQuantityCreateDTO request) {
        return availableEquipmentNodeService.create(request);
    }

    @Operation(summary = "Изменить информацию о досупных деталях на складе")
    @PutMapping("/available-equipment")
    public EquipmentNodeQuantityReadDTO updateAvailableEquipment(@RequestBody EquipmentNodeQuantityUpdateDTO request) {
        return availableEquipmentNodeService.save(request);
    }

    @Operation(summary = "Пометить заказ на сборку как собранный")
    @PutMapping("/assembly-orders/{id}/assemble")
    public AssemblyOrderReadDTO assembleOrder(@PathVariable UUID id) {
        return assemblyOrderService.assemble(id);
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

    @Operation(summary = "Создать автомобиль")
    @PostMapping("/cars/create")
    public CarReadDTO carsCreate(@RequestBody CarCreateDTO request) {
        return carService.create(request);
    }

    @Operation(summary = "Обновить автомобиль")
    @PutMapping("/cars")
    public CarReadDTO carsUpdate(@RequestBody CarUpdateDTO request) {
        return carService.save(request);
    }

    @Operation(summary = "Удалить автомобиль")
    @DeleteMapping("/cars/{id}")
    public void carsDelete(@PathVariable UUID id) {
        carService.deleteById(id);
    }

    @Operation(summary = "Удалить все автомобили")
    @DeleteMapping("/cars")
    public void carsDeleteAll() {
        carService.deleteAll();
    }
}
