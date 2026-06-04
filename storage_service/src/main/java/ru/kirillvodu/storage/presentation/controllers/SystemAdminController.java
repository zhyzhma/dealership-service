package ru.kirillvodu.storage.presentation.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.storage.application.contracts.DTO.create.CarCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.create.EquipmentNodeQuantityCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.create.StorageAdminCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.EquipmentNodeQuantityReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.StorageAdminReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.CarUpdateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.EquipmentNodeQuantityUpdateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.StorageAdminUpdateDTO;
import ru.kirillvodu.storage.application.servicies.AvailableEquipmentNodeService;
import ru.kirillvodu.storage.application.servicies.CarService;
import ru.kirillvodu.storage.application.servicies.StorageAdminService;

import java.util.List;
import java.util.UUID;

@Tag(name = "System Admin", description = "CRUD операции всех сущностей, доступные администратору системы")
@RestController
@RequestMapping("/api/system_admin")
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
public class SystemAdminController {
    private final CarService carService;
    private final AvailableEquipmentNodeService availableEquipmentNodeService;
    private final StorageAdminService storageAdminService;

    public SystemAdminController(CarService carService,
                                 AvailableEquipmentNodeService availableEquipmentNodeService,
                                 StorageAdminService storageAdminService) {
        this.carService = carService;
        this.availableEquipmentNodeService = availableEquipmentNodeService;
        this.storageAdminService = storageAdminService;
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
    @Operation(summary = "Список деталей в наличии")
    @GetMapping("/available-equipment")
    public List<EquipmentNodeQuantityReadDTO> availableEquipmentNodesGetAll() {
        return availableEquipmentNodeService.getAll();
    }

    @Operation(summary = "Деталь в наличии по id")
    @GetMapping("/available-equipment/{id}")
    public EquipmentNodeQuantityReadDTO availableEquipmentNodesGetById(@PathVariable UUID id) {
        return availableEquipmentNodeService.getById(id);
    }

    @Operation(summary = "Создать деталь в наличии")
    @PostMapping("/available-equipment")
    public EquipmentNodeQuantityReadDTO availableEquipmentNodesCreate(@RequestBody EquipmentNodeQuantityCreateDTO request) {
        return availableEquipmentNodeService.create(request);
    }

    @Operation(summary = "Обновить деталь в наличии")
    @PutMapping("/available-equipment")
    public EquipmentNodeQuantityReadDTO availableEquipmentNodesUpdate(@RequestBody EquipmentNodeQuantityUpdateDTO request) {
        return availableEquipmentNodeService.save(request);
    }

    @Operation(summary = "Удалить деталь в наличии по id")
    @DeleteMapping("/available-equipment/{id}")
    public void availableEquipmentNodesDelete(@PathVariable UUID id) {
        availableEquipmentNodeService.deleteById(id);
    }

    @Operation(summary = "Удалить все детали в наличии")
    @DeleteMapping("/available-equipment")
    public void availableEquipmentNodesDeleteAll() {
        availableEquipmentNodeService.deleteAll();
    }
    @Operation(summary = "Список всех администраторов складов")
    @GetMapping("/storage-admins")
    public List<StorageAdminReadDTO> storageAdminsGetAll() {
        return storageAdminService.getAll();
    }

    @Operation(summary = "Администратор склада по id")
    @GetMapping("/storage-admins/{id}")
    public StorageAdminReadDTO storageAdminsGetById(@PathVariable UUID id) {
        return storageAdminService.getById(id);
    }

    @Operation(summary = "Создать администратора склада")
    @PostMapping("/storage-admins")
    public StorageAdminReadDTO storageAdminsCreate(@RequestBody StorageAdminCreateDTO request) {
        return storageAdminService.create(request);
    }

    @Operation(summary = "Обновить информацию об администраторе склада")
    @PutMapping("/storage-admins")
    public StorageAdminReadDTO storageAdminsUpdate(@RequestBody StorageAdminUpdateDTO request) {
        return storageAdminService.update(request);
    }

    @Operation(summary = "Удалить администратора склада по id")
    @DeleteMapping("/storage-admins/{id}")
    public void storageAdminsDelete(@PathVariable UUID id) {
        storageAdminService.deleteById(id);
    }

    @Operation(summary = "Удалить всех администраторов склада")
    @DeleteMapping("/storage-admins")
    public void storageAdminsDeleteAll() {
        storageAdminService.deleteAll();
    }
}
