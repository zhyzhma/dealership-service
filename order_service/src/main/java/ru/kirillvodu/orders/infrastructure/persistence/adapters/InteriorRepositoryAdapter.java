package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.InteriorRepository;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Interior;
import ru.kirillvodu.orders.infrastructure.persistence.entities.InteriorEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.CarModelEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.InteriorEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class InteriorRepositoryAdapter implements InteriorRepository {
    private final InteriorEntityRepository repository;
    private final CarModelEntityRepository carModelRepository;

    public InteriorRepositoryAdapter(InteriorEntityRepository repository, CarModelEntityRepository carModelRepository) {
        this.repository = repository;
        this.carModelRepository = carModelRepository;
    }

    @Override
    public List<Interior> getAll() {
        return repository.findAllByRemovedFalse().stream().map(InteriorEntity::toDomain).toList();
    }

    @Override
    public Optional<Interior> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(InteriorEntity::toDomain);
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
        List<InteriorEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public Interior save(Interior interior) {
        return repository.save(
                InteriorEntity.fromDomain(interior, AdapterSupport.resolveModels(interior.compatibleModels(), carModelRepository))
        ).toDomain();
    }
}
