package ru.kirillvodu.orders.presentation.controllers;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarConfigurationReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.orders.application.filters.BasicConfigurationFilter;
import ru.kirillvodu.orders.application.filters.CarFilter;
import ru.kirillvodu.orders.application.servicies.BasicConfigurationService;
import ru.kirillvodu.orders.application.servicies.CarService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Public", description = "Действия, доступные всем пользователям")
@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final BasicConfigurationService configurationService;

    public PublicController(BasicConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    @Operation(summary = "Получить список базовых комплектаций")
    @GetMapping("/basic-configurations")
    public List<CarConfigurationReadDTO> getBasicConfigurations() {
        return configurationService.getAll();
    }

    @Operation(summary = "Получить базовую комплектацию по id")
    @GetMapping("/basic-configurations/{id}")
    public CarConfigurationReadDTO getBasicConfigurationById(@PathVariable UUID id) {
        return configurationService.getById(id);
    }

    @Operation(summary = "Фильтровать базовые комплектации по модели (UUID) и узлам")
    @PostMapping("/basic-configurations/filter")
    public List<CarConfigurationReadDTO> filterBasicConfigurations(@RequestBody BasicConfigurationFilter filter) {
        return configurationService.getByFilter(filter);
    }
}
