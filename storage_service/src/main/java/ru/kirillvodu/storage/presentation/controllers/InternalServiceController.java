package ru.kirillvodu.storage.presentation.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.storage.application.contracts.DTO.create.CarCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.CarUpdateDTO;
import ru.kirillvodu.storage.application.servicies.CarService;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Tag(name = "Internal", description = "Эндпоинты для межсервисного взаимодействия (только INTERNAL_SERVICE)")
@RestController
@RequestMapping("/inner")
@PreAuthorize("hasRole('INTERNAL_SERVICE')")
public class InternalServiceController {
    private final CarService carService;

    public InternalServiceController(CarService carService) {
        this.carService = carService;
    }

    @Operation(summary = "Получить список всех автомобилей на складе")
    @GetMapping("/cars")
    public List<CarReadDTO> getAvailableCars() {
        return carService.getAll();
    }

    @Operation(summary = "Получить автомобиль по id")
    @GetMapping("/cars/{id}")
    public CarReadDTO getCarById(@PathVariable UUID id) {
        return carService.getById(id);
    }

    @Operation(summary = "Получить автомобили по набору id (batch)")
    @PostMapping("/cars/by-ids")
    public List<CarReadDTO> getCarsByIds(@RequestBody Set<UUID> ids) {
        return carService.getByIds(ids);
    }

    @Operation(summary = "Создать автомобиль на складе")
    @PostMapping("/cars")
    public CarReadDTO createCar(@RequestBody CarCreateDTO request) {
        return carService.create(request);
    }

    @Operation(summary = "Обновить автомобиль на складе")
    @PutMapping("/cars")
    public CarReadDTO updateCar(@RequestBody CarUpdateDTO request) {
        return carService.save(request);
    }

    @Operation(summary = "Удалить автомобиль по id")
    @DeleteMapping("/cars/{id}")
    public void deleteCar(@PathVariable UUID id) {
        carService.deleteById(id);
    }

    @Operation(summary = "Удалить все автомобили со склада")
    @DeleteMapping("/cars")
    public void deleteAllCars() {
        carService.deleteAll();
    }
}
