package ru.kirillvodu.storage.presentation.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kirillvodu.storage.application.contracts.DTO.create.AssemblyOrderCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.AssemblyOrderReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.AssemblyOrderUpdateDTO;
import ru.kirillvodu.storage.application.servicies.AssemblyOrderService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Assembly Orders", description = "Управление сборочными заказами")
@RestController
@RequestMapping("/api/assembly-orders")
@PreAuthorize("hasAnyRole('STORAGE_ADMIN', 'SYSTEM_ADMIN')")
public class AssemblyOrderController {

    private final AssemblyOrderService assemblyOrderService;

    public AssemblyOrderController(AssemblyOrderService assemblyOrderService) {
        this.assemblyOrderService = assemblyOrderService;
    }

    @Operation(summary = "Получить все сборочные заказы")
    @GetMapping
    public List<AssemblyOrderReadDTO> getAll() {
        return assemblyOrderService.getAll();
    }

    @Operation(summary = "Получить сборочный заказ по id")
    @GetMapping("/{id}")
    public AssemblyOrderReadDTO getById(@PathVariable UUID id) {
        return assemblyOrderService.getById(id);
    }

    @Operation(summary = "Создать сборочный заказ")
    @PostMapping
    public AssemblyOrderReadDTO create(@RequestBody @Valid AssemblyOrderCreateDTO request) {
        return assemblyOrderService.create(request);
    }

    @Operation(summary = "Обновить сборочный заказ")
    @PutMapping
    public AssemblyOrderReadDTO save(@RequestBody @Valid AssemblyOrderUpdateDTO request) {
        return assemblyOrderService.save(request);
    }

    @Operation(summary = "Удалить сборочный заказ по id")
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable UUID id) {
        assemblyOrderService.deleteById(id);
    }

    @Operation(summary = "Удалить все сборочные заказы")
    @DeleteMapping
    public void deleteAll() {
        assemblyOrderService.deleteAll();
    }
}
