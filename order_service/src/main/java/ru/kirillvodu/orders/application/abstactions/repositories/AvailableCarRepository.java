package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.application.filters.CarFilter;
import ru.kirillvodu.orders.domain.car.Car;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AvailableCarRepository {
    List<Car> getAll();
    List<Car> getByFilter(CarFilter filter);
    Optional<Car> getById(UUID id);
}
