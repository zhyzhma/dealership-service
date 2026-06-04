package ru.kirillvodu.storage.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.storage.infrastructure.persistence.entities.CarEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AvailableCarEntityRepository extends JpaRepository<CarEntity, UUID> {
    List<CarEntity> findAllByRemovedFalse();
    List<CarEntity> findAllByIdInAndRemovedFalse(Collection<UUID> ids);
    Optional<CarEntity> findByIdAndRemovedFalse(UUID id);
}
