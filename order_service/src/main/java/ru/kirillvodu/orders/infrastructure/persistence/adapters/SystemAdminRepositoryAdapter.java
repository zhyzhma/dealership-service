package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.SystemAdminRepository;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.users.SystemAdmin;
import ru.kirillvodu.orders.infrastructure.persistence.entities.SystemAdminEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.SystemAdminEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SystemAdminRepositoryAdapter implements SystemAdminRepository {
    private final SystemAdminEntityRepository repository;

    public SystemAdminRepositoryAdapter(SystemAdminEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<SystemAdmin> getAll() {
        return repository.findAllByRemovedFalse().stream().map(SystemAdminEntity::toDomain).toList();
    }

    @Override
    public Optional<SystemAdmin> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(SystemAdminEntity::toDomain);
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
        List<SystemAdminEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public SystemAdmin persist(SystemAdmin admin, UUID keycloakId) {
        return repository.save(SystemAdminEntity.fromDomain(admin, keycloakId)).toDomain();
    }

    @Override
    public SystemAdmin update(SystemAdmin admin) {
        SystemAdminEntity adminEntity = repository.findById(admin.id())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("SystemAdmin", admin.id()));
        return repository.save(SystemAdminEntity.fromDomain(admin,
                adminEntity.getKeycloakId())).toDomain();
    }
}
