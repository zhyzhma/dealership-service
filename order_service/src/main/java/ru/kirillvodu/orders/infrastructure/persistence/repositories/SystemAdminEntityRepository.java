package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.SystemAdminEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SystemAdminEntityRepository extends JpaRepository<SystemAdminEntity, UUID> {
    List<SystemAdminEntity> findAllByRemovedFalse();
    Optional<SystemAdminEntity> findByIdAndRemovedFalse(UUID id);
    Optional<SystemAdminEntity> findByKeycloakId(UUID keycloakId);
}
