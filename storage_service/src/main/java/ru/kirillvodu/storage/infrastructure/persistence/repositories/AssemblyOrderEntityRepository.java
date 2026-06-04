package ru.kirillvodu.storage.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.storage.infrastructure.persistence.entities.AssemblyOrderEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssemblyOrderEntityRepository extends JpaRepository<AssemblyOrderEntity, UUID> {
    List<AssemblyOrderEntity> findAllByRemovedFalse();
    Optional<AssemblyOrderEntity> findByIdAndRemovedFalse(UUID id);
    Optional<AssemblyOrderEntity> findByOrderIdAndRemovedFalse(UUID orderId);
}
