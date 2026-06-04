package ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes;

import ru.kirillvodu.orders.domain.car.equipment_nodes.SteeringWheel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SteeringWheelRepository {
    List<SteeringWheel> getAll();
    Optional<SteeringWheel> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    SteeringWheel save(SteeringWheel steeringWheel);
}
