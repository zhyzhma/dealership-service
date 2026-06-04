package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomCarOrderRepository {
    List<CustomCarOrder> getAll();
    List<CustomCarOrder> getByClientId(UUID clientId);
    Optional<CustomCarOrder> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    CustomCarOrder save(CustomCarOrder order);
}
