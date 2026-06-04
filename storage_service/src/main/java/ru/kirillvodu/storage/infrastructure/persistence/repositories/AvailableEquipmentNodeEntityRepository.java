package ru.kirillvodu.storage.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.storage.infrastructure.persistence.entities.AvailableEquipmentNodeEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AvailableEquipmentNodeEntityRepository extends JpaRepository<AvailableEquipmentNodeEntity, UUID> {
    List<AvailableEquipmentNodeEntity> findAllByRemovedFalse();
    Optional<AvailableEquipmentNodeEntity> findByIdAndRemovedFalse(UUID id);
    Optional<AvailableEquipmentNodeEntity> findByNodeIdAndRemovedFalse(UUID id);
    List<AvailableEquipmentNodeEntity> findAllByNodeIdInAndRemovedFalse(Collection<UUID> nodeIds);
}
