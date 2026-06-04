package ru.kirillvodu.storage.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.storage.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.storage.domain.Car;
import ru.kirillvodu.storage.infrastructure.persistence.entities.CarEntity;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AvailableCarEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class AvailableCarRepositoryAdapter implements AvailableCarRepository {
    private final AvailableCarEntityRepository availableCarRepository;;

    public AvailableCarRepositoryAdapter(
            AvailableCarEntityRepository availableCarRepository
    ) {
        this.availableCarRepository = availableCarRepository;
    }

    @Override
    public List<Car> getAll() {
        return availableCarRepository.findAllByRemovedFalse().stream()
                .map(CarEntity::toDomain)
                .toList();
    }

    @Override
    public List<Car> getByIds(Set<UUID> ids) {
        return availableCarRepository.findAllByIdInAndRemovedFalse(ids).stream()
                .map(CarEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Car> getById(UUID id) {
        return availableCarRepository.findByIdAndRemovedFalse(id).map(CarEntity::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        availableCarRepository.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            availableCarRepository.save(entity);
        });
    }

    @Override
    public void deleteAll() {
        List<CarEntity> entities = availableCarRepository.findAllByRemovedFalse();
        entities.forEach(x -> x.setRemoved(true));
        availableCarRepository.saveAll(entities);
    }

    @Override
    public Car save(Car car) {
        return availableCarRepository.save(CarEntity.fromDomain(car)).toDomain();
    }
}
