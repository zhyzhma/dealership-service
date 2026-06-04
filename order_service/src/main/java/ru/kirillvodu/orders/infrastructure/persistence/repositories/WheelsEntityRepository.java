package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.WheelsEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WheelsEntityRepository extends JpaRepository<WheelsEntity, UUID> {
    List<WheelsEntity> findAllByRemovedFalse();
    List<WheelsEntity> findAllByIdInAndRemovedFalse(Collection<UUID> ids);
    Optional<WheelsEntity> findByIdAndRemovedFalse(UUID id);
}
