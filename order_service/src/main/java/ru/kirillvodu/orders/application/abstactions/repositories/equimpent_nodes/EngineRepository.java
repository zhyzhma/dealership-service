package ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes;

import ru.kirillvodu.orders.domain.car.equipment_nodes.Engine;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EngineRepository {
    List<Engine> getAll();
    Optional<Engine> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    Engine save(Engine engine);
}
