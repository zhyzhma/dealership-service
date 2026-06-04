package ru.kirillvodu.storage.application.abstactions.repositories;

import ru.kirillvodu.storage.domain.Car;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface AvailableCarRepository {
    List<Car> getAll();
    List<Car> getByIds(Set<UUID> ids);
    Optional<Car> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    Car save(Car car);
}
