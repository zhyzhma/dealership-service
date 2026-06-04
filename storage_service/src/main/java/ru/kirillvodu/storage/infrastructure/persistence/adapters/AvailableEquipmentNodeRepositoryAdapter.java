package ru.kirillvodu.storage.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.storage.application.abstactions.repositories.AvailableEquipmentNodeRepository;
import ru.kirillvodu.storage.domain.EquipmentNodeQuantity;
import ru.kirillvodu.storage.infrastructure.persistence.entities.AvailableEquipmentNodeEntity;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AvailableEquipmentNodeEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AvailableEquipmentNodeRepositoryAdapter implements AvailableEquipmentNodeRepository {
    private final AvailableEquipmentNodeEntityRepository repository;

    public AvailableEquipmentNodeRepositoryAdapter(AvailableEquipmentNodeEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<EquipmentNodeQuantity> getAll() {
        return repository.findAllByRemovedFalse().stream().map(AvailableEquipmentNodeEntity::toDomain).toList();
    }

    @Override
    public Optional<EquipmentNodeQuantity> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(AvailableEquipmentNodeEntity::toDomain);
    }

    @Override
    public Optional<EquipmentNodeQuantity> getByNodeId(UUID id) {
        return repository.findByNodeIdAndRemovedFalse(id).map(AvailableEquipmentNodeEntity::toDomain);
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
        List<AvailableEquipmentNodeEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public EquipmentNodeQuantity save(EquipmentNodeQuantity equipmentNodeQuantity) {
        return repository.save(AvailableEquipmentNodeEntity.fromDomain(equipmentNodeQuantity)).toDomain();
    }
}
