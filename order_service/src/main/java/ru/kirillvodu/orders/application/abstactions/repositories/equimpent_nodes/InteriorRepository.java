package ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes;

import ru.kirillvodu.orders.domain.car.equipment_nodes.Interior;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InteriorRepository {
    List<Interior> getAll();
    Optional<Interior> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    Interior save(Interior interior);
}
