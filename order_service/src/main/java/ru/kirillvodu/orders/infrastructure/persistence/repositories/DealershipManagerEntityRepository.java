package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.DealershipManagerEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DealershipManagerEntityRepository extends JpaRepository<DealershipManagerEntity, UUID> {
    List<DealershipManagerEntity> findAllByRemovedFalse();
    Optional<DealershipManagerEntity> findByIdAndRemovedFalse(UUID id);
    Optional<DealershipManagerEntity> findByKeycloakId(UUID keycloakId);
}
