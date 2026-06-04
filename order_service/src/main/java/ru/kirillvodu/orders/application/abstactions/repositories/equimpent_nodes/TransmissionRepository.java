package ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes;

import ru.kirillvodu.orders.domain.car.equipment_nodes.Transmission;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransmissionRepository {
    List<Transmission> getAll();
    Optional<Transmission> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    Transmission save(Transmission transmission);
}
