package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.TransmissionEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransmissionEntityRepository extends JpaRepository<TransmissionEntity, UUID> {
    List<TransmissionEntity> findAllByRemovedFalse();
    List<TransmissionEntity> findAllByIdInAndRemovedFalse(Collection<UUID> ids);
    Optional<TransmissionEntity> findByIdAndRemovedFalse(UUID id);
}
