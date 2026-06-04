package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarModelRepository {
    List<CarModel> getAll();
    Optional<CarModel> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    CarModel save(CarModel client);
}
