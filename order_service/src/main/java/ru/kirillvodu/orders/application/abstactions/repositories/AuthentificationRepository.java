package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.Optional;
import java.util.UUID;

public interface AuthentificationRepository {
    Optional<UUID> getClientAuthentificationId(UUID clientId);
    Optional<Client> getClientByAuthentificationId(UUID authId);
    Optional<DealershipManager> getDealershipManagerByAuthentificationId(UUID authId);
}
