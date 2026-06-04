package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.CarModelRepository;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CarModelEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.CarModelEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CarModelRepositoryAdapter implements CarModelRepository {
    private final CarModelEntityRepository repository;

    public CarModelRepositoryAdapter(CarModelEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<CarModel> getAll() {
        return repository.findAllByRemovedFalse().stream().map(CarModelEntity::toDomain).toList();
    }

    @Override
    public Optional<CarModel> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(CarModelEntity::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        repository.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            AdapterSupport.markRemoved(entity);
            repository.save(entity);
        });
    }

    @Override
    public void deleteAll() {
        List<CarModelEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(AdapterSupport::markRemoved);
        repository.saveAll(entities);
    }

    @Override
    public CarModel save(CarModel carModel) {
        CarModelEntity entity = CarModelEntity.fromDomain(carModel);
        return repository.save(entity).toDomain();
    }
}
