package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.SteeringWheelRepository;
import ru.kirillvodu.orders.domain.car.equipment_nodes.SteeringWheel;
import ru.kirillvodu.orders.infrastructure.persistence.entities.SteeringWheelEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.CarModelEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.SteeringWheelEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SteeringWheelRepositoryAdapter implements SteeringWheelRepository {
    private final SteeringWheelEntityRepository repository;
    private final CarModelEntityRepository carModelRepository;

    public SteeringWheelRepositoryAdapter(SteeringWheelEntityRepository repository, CarModelEntityRepository carModelRepository) {
        this.repository = repository;
        this.carModelRepository = carModelRepository;
    }

    @Override
    public List<SteeringWheel> getAll() {
        return repository.findAllByRemovedFalse().stream().map(SteeringWheelEntity::toDomain).toList();
    }

    @Override
    public Optional<SteeringWheel> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(SteeringWheelEntity::toDomain);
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
        List<SteeringWheelEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public SteeringWheel save(SteeringWheel steeringWheel) {
        return repository.save(
                SteeringWheelEntity.fromDomain(steeringWheel, AdapterSupport.resolveModels(steeringWheel.compatibleModels(), carModelRepository))
        ).toDomain();
    }
}
