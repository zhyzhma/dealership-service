package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.SteeringWheelEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SteeringWheelEntityRepository extends JpaRepository<SteeringWheelEntity, UUID> {
    List<SteeringWheelEntity> findAllByRemovedFalse();
    List<SteeringWheelEntity> findAllByIdInAndRemovedFalse(Collection<UUID> ids);
    Optional<SteeringWheelEntity> findByIdAndRemovedFalse(UUID id);
}
