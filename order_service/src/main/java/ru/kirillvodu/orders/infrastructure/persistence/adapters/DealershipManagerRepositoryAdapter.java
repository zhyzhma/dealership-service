package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.DealershipManagerRepository;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.users.DealershipManager;
import ru.kirillvodu.orders.infrastructure.persistence.entities.DealershipManagerEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.DealershipManagerEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DealershipManagerRepositoryAdapter implements DealershipManagerRepository {
    private final DealershipManagerEntityRepository repository;

    public DealershipManagerRepositoryAdapter(DealershipManagerEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<DealershipManager> getAll() {
        return repository.findAllByRemovedFalse().stream().map(DealershipManagerEntity::toDomain).toList();
    }

    @Override
    public Optional<DealershipManager> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(DealershipManagerEntity::toDomain);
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
        List<DealershipManagerEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public DealershipManager persist(DealershipManager manager, UUID keycloakId) {
        return repository.save(DealershipManagerEntity.fromDomain(manager, keycloakId)).toDomain();
    }

    @Override
    public DealershipManager update(DealershipManager manager) {
        DealershipManagerEntity managerEntity = repository.findById(manager.id())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("DealershipManager", manager.id()));
        return repository.save(DealershipManagerEntity.fromDomain(manager,
                managerEntity.getKeycloakId())).toDomain();
    }
}
