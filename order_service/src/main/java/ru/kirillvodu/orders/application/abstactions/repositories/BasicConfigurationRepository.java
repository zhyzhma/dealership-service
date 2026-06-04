package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.application.filters.BasicConfigurationFilter;
import ru.kirillvodu.orders.domain.car.abstactions.CarConfiguration;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BasicConfigurationRepository {
    List<CarConfiguration> getAll();
    List<CarConfiguration> getByFilter(BasicConfigurationFilter filter);
    Optional<CarConfiguration> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    CarConfiguration save(CarConfiguration configuration);
}
