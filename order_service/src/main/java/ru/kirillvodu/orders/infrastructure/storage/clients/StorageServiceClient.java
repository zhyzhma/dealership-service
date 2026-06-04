package ru.kirillvodu.orders.infrastructure.storage.clients;

import ru.kirillvodu.orders.infrastructure.storage.DTO.StorageCarDTO;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface StorageServiceClient {

    List<StorageCarDTO> getAllCars();

    List<StorageCarDTO> getCarsByIds(Set<UUID> ids);

    Optional<StorageCarDTO> getCarById(UUID id);
}
