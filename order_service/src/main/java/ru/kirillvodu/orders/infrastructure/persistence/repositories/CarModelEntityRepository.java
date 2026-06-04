package ru.kirillvodu.orders.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CarModelEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarModelEntityRepository extends JpaRepository<CarModelEntity, UUID> {
    List<CarModelEntity> findAllByRemovedFalse();

    Optional<CarModelEntity> findByIdAndRemovedFalse(UUID id);

    Optional<CarModelEntity> findByBrandAndModelAndRemovedFalse(String brand, String model);
}
