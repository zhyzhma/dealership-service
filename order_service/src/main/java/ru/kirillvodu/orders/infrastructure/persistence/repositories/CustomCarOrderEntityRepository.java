package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CustomCarOrderEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomCarOrderEntityRepository extends JpaRepository<CustomCarOrderEntity, UUID> {
    List<CustomCarOrderEntity> findAllByRemovedFalse();
    Optional<CustomCarOrderEntity> findByIdAndRemovedFalse(UUID id);
    List<CustomCarOrderEntity> findByClientIdAndRemovedFalse(UUID clientId);
}
