package ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes;

import ru.kirillvodu.orders.domain.car.equipment_nodes.Bodywork;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BodyworkRepository {
    List<Bodywork> getAll();
    Optional<Bodywork> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    Bodywork save(Bodywork bodywork);
}
