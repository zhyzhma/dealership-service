package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.BodyworkRepository;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Bodywork;
import ru.kirillvodu.orders.infrastructure.persistence.entities.BodyworkEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.BodyworkEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.CarModelEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BodyworkRepositoryAdapter implements BodyworkRepository {
    private final BodyworkEntityRepository repository;
    private final CarModelEntityRepository carModelRepository;

    public BodyworkRepositoryAdapter(BodyworkEntityRepository repository, CarModelEntityRepository carModelRepository) {
        this.repository = repository;
        this.carModelRepository = carModelRepository;
    }

    @Override
    public List<Bodywork> getAll() {
        return repository.findAllByRemovedFalse().stream().map(BodyworkEntity::toDomain).toList();
    }

    @Override
    public Optional<Bodywork> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(BodyworkEntity::toDomain);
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
        List<BodyworkEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public Bodywork save(Bodywork bodywork) {
        return repository.save(
                BodyworkEntity.fromDomain(bodywork, AdapterSupport.resolveModels(bodywork.compatibleModels(), carModelRepository))
        ).toDomain();
    }
}
