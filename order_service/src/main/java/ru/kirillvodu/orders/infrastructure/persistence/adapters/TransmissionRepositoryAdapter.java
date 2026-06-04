package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.TransmissionRepository;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Transmission;
import ru.kirillvodu.orders.infrastructure.persistence.entities.TransmissionEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.CarModelEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.TransmissionEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TransmissionRepositoryAdapter implements TransmissionRepository {
    private final TransmissionEntityRepository repository;
    private final CarModelEntityRepository carModelRepository;

    public TransmissionRepositoryAdapter(TransmissionEntityRepository repository, CarModelEntityRepository carModelRepository) {
        this.repository = repository;
        this.carModelRepository = carModelRepository;
    }

    @Override
    public List<Transmission> getAll() {
        return repository.findAllByRemovedFalse().stream().map(TransmissionEntity::toDomain).toList();
    }

    @Override
    public Optional<Transmission> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(TransmissionEntity::toDomain);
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
        List<TransmissionEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public Transmission save(Transmission transmission) {
        return repository.save(
                TransmissionEntity.fromDomain(transmission, AdapterSupport.resolveModels(transmission.compatibleModels(), carModelRepository))
        ).toDomain();
    }
}
