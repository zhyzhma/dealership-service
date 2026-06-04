package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.BodyworkEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BodyworkEntityRepository extends JpaRepository<BodyworkEntity, UUID> {
    List<BodyworkEntity> findAllByRemovedFalse();
    List<BodyworkEntity> findAllByIdInAndRemovedFalse(Collection<UUID> ids);
    Optional<BodyworkEntity> findByIdAndRemovedFalse(UUID id);
}
