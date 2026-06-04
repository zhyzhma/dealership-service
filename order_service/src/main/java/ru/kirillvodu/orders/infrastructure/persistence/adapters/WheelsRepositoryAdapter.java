package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.WheelsRepository;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Wheels;
import ru.kirillvodu.orders.infrastructure.persistence.entities.WheelsEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.CarModelEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.WheelsEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class WheelsRepositoryAdapter implements WheelsRepository {
    private final WheelsEntityRepository repository;
    private final CarModelEntityRepository carModelRepository;

    public WheelsRepositoryAdapter(WheelsEntityRepository repository, CarModelEntityRepository carModelRepository) {
        this.repository = repository;
        this.carModelRepository = carModelRepository;
    }

    @Override
    public List<Wheels> getAll() {
        return repository.findAllByRemovedFalse().stream().map(WheelsEntity::toDomain).toList();
    }

    @Override
    public Optional<Wheels> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(WheelsEntity::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        repository.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            repository.save(entity);
        });
    }

    @Override
    public void deleteAll() {
        List<WheelsEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public Wheels save(Wheels wheels) {
        return repository.save(
                WheelsEntity.fromDomain(wheels, AdapterSupport.resolveModels(wheels.compatibleModels(), carModelRepository))
        ).toDomain();
    }
}
