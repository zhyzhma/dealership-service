package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AvailableCarOrderRepository {
    List<AvailableCarOrder> getAll();
    List<AvailableCarOrder> getByClientId(UUID clientId);
    Optional<AvailableCarOrder> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    AvailableCarOrder save(AvailableCarOrder order);
}
