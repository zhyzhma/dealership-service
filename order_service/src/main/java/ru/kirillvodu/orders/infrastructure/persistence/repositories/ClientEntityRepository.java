package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientEntityRepository extends JpaRepository<ClientEntity, UUID> {
    List<ClientEntity> findAllByRemovedFalse();
    Optional<ClientEntity> findByIdAndRemovedFalse(UUID id);
    Optional<ClientEntity> findByKeycloakId(UUID keycloakId);
}
