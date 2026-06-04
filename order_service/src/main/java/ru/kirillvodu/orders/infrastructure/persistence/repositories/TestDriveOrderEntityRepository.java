package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.TestDriveOrderEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestDriveOrderEntityRepository extends JpaRepository<TestDriveOrderEntity, UUID> {
    List<TestDriveOrderEntity> findAllByRemovedFalse();
    Optional<TestDriveOrderEntity> findByIdAndRemovedFalse(UUID id);
    List<TestDriveOrderEntity> findAllByClientIdAndRemovedFalse(UUID clientId);
}
