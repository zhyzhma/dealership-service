package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.kirillvodu.orders.infrastructure.persistence.entities.BasicConfigurationEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BasicConfigurationEntityRepository extends JpaRepository<BasicConfigurationEntity, UUID>, JpaSpecificationExecutor<BasicConfigurationEntity> {
    List<BasicConfigurationEntity> findAllByRemovedFalse();
    Optional<BasicConfigurationEntity> findByIdAndRemovedFalse(UUID id);
}
