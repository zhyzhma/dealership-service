package ru.kirillvodu.storage.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.storage.application.abstactions.repositories.StorageAdminRepository;
import ru.kirillvodu.storage.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.storage.domain.StorageAdmin;
import ru.kirillvodu.storage.infrastructure.persistence.entities.StorageAdminEntity;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.StorageAdminEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class StorageAdminRepositoryAdapter implements StorageAdminRepository {
    private final StorageAdminEntityRepository repository;

    public StorageAdminRepositoryAdapter(StorageAdminEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<StorageAdmin> getAll() {
        return repository.findAllByRemovedFalse().stream().map(StorageAdminEntity::toDomain).toList();
    }

    @Override
    public Optional<StorageAdmin> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(StorageAdminEntity::toDomain);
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
        List<StorageAdminEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public StorageAdmin persist(StorageAdmin admin, UUID keycloakId) {
        return repository.save(StorageAdminEntity.fromDomain(admin, keycloakId)).toDomain();
    }

    @Override
    public StorageAdmin update(StorageAdmin admin) {
        StorageAdminEntity adminEntity = repository.findById(admin.id())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("StorageAdmin", admin.id()));
        return repository.save(StorageAdminEntity.fromDomain(admin,
                adminEntity.getKeycloakId())).toDomain();
    }
}
