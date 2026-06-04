package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.AvailableCarOrderEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AvailableCarOrderEntityRepository extends JpaRepository<AvailableCarOrderEntity, UUID> {
    List<AvailableCarOrderEntity> findAllByRemovedFalse();
    Optional<AvailableCarOrderEntity> findByIdAndRemovedFalse(UUID id);
    List<AvailableCarOrderEntity> findByClientIdAndRemovedFalse(UUID clientId);
}
