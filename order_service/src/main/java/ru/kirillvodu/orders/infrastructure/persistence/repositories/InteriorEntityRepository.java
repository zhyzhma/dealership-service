package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.InteriorEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InteriorEntityRepository extends JpaRepository<InteriorEntity, UUID> {
    List<InteriorEntity> findAllByRemovedFalse();
    List<InteriorEntity> findAllByIdInAndRemovedFalse(Collection<UUID> ids);
    Optional<InteriorEntity> findByIdAndRemovedFalse(UUID id);
}
