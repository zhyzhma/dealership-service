package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.EngineRepository;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Engine;
import ru.kirillvodu.orders.infrastructure.persistence.entities.EngineEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.CarModelEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.EngineEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class EngineRepositoryAdapter implements EngineRepository {
    private final EngineEntityRepository repository;
    private final CarModelEntityRepository carModelRepository;

    public EngineRepositoryAdapter(EngineEntityRepository repository, CarModelEntityRepository carModelRepository) {
        this.repository = repository;
        this.carModelRepository = carModelRepository;
    }

    @Override
    public List<Engine> getAll() {
        return repository.findAllByRemovedFalse().stream().map(EngineEntity::toDomain).toList();
    }

    @Override
    public Optional<Engine> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(EngineEntity::toDomain);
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
        List<EngineEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public Engine save(Engine engine) {
        return repository.save(
                EngineEntity.fromDomain(engine, AdapterSupport.resolveModels(engine.compatibleModels(), carModelRepository))
        ).toDomain();
    }
}
