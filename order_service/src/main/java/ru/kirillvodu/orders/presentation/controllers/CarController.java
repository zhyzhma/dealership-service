package ru.kirillvodu.orders.presentation.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarConfigurationReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.orders.application.filters.BasicConfigurationFilter;
import ru.kirillvodu.orders.application.filters.CarFilter;
import ru.kirillvodu.orders.application.servicies.BasicConfigurationService;
import ru.kirillvodu.orders.application.servicies.CarService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Car", description = "Доступ к автомобилям в наличии")
@RestController
@RequestMapping("/api/cars")
@PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'DEALERSHIP_MANAGER', 'CLIENT')")
public class CarController {
    private final CarService carService;

    public CarController(CarService carService,
                            BasicConfigurationService configurationService) {
        this.carService = carService;
    }

    @Operation(summary = "Получить список доступных автомобилей в наличии")
    @GetMapping("")
    public List<CarReadDTO> getAvailableCars() {
        return carService.getAll();
    }

    @Operation(summary = "Получить автомобиль по id")
    @GetMapping("/{id}")
    public CarReadDTO getCarById(@PathVariable UUID id) {
        return carService.getById(id);
    }

    @Operation(summary = "Фильтровать автомобили по цене, модели (UUID), кузову, типу топлива, мощности, объему, КПП, приводу, цвету")
    @PostMapping("/filter")
    public List<CarReadDTO> filterCars(@RequestBody CarFilter filter) {
        return carService.getByFilter(filter);
    }
}
