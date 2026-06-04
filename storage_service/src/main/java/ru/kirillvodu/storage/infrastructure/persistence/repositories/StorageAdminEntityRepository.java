package ru.kirillvodu.storage.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.storage.infrastructure.persistence.entities.StorageAdminEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StorageAdminEntityRepository extends JpaRepository<StorageAdminEntity, UUID> {
    List<StorageAdminEntity> findAllByRemovedFalse();
    Optional<StorageAdminEntity> findByIdAndRemovedFalse(UUID id);
    Optional<StorageAdminEntity> findByKeycloakId(UUID keycloakId);
}
