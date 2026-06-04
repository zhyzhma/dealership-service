package ru.kirillvodu.storage.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.storage.application.abstactions.repositories.AssemblyOrderRepository;
import ru.kirillvodu.storage.domain.orders.AssemblyOrder;
import ru.kirillvodu.storage.infrastructure.persistence.entities.AssemblyOrderEntity;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.AssemblyOrderEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AssemblyOrderRepositoryAdapter implements AssemblyOrderRepository {

    private final AssemblyOrderEntityRepository repository;

    public AssemblyOrderRepositoryAdapter(AssemblyOrderEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AssemblyOrder> getAll() {
        return repository.findAllByRemovedFalse().stream()
                .map(AssemblyOrderEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<AssemblyOrder> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(AssemblyOrderEntity::toDomain);
    }

    @Override
    public Optional<AssemblyOrder> getByOrderId(UUID orderId) {
        return repository.findByOrderIdAndRemovedFalse(orderId).map(AssemblyOrderEntity::toDomain);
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
        List<AssemblyOrderEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public AssemblyOrder save(AssemblyOrder assemblyOrder) {
        return repository.save(AssemblyOrderEntity.fromDomain(assemblyOrder)).toDomain();
    }
}
