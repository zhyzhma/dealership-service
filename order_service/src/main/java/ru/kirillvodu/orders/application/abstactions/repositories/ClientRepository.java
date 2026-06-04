package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.domain.users.Client;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientRepository {
    List<Client> getAll();
    Optional<Client> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    Client persist(Client client, UUID keycloakId);
    Client update(Client client);
}
