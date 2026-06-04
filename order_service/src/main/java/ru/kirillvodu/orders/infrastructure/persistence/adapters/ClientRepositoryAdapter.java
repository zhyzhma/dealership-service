package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.ClientRepository;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.ClientEntityRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ClientRepositoryAdapter implements ClientRepository {
    private final ClientEntityRepository repository;

    public ClientRepositoryAdapter(ClientEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Client> getAll() {
        return repository.findAllByRemovedFalse().stream().map(ClientEntity::toDomain).toList();
    }

    @Override
    public Optional<Client> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(ClientEntity::toDomain);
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
        List<ClientEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public Client persist(Client client, UUID keycloakId) {
        return repository.save(ClientEntity.fromDomain(client, keycloakId)).toDomain();
    }

    @Override
    public Client update(Client client) {
        ClientEntity clientEntity = repository.findById(client.id())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Client", client.id()));
        return repository.save(ClientEntity.fromDomain(client,
                clientEntity.getKeycloakId())).toDomain();
    }
}
