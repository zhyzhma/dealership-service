package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.AuthentificationRepository;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.users.DealershipManager;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.DealershipManagerEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.ClientEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.DealershipManagerEntityRepository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AuthentificationRepositoryAdapter implements AuthentificationRepository {
    private final ClientEntityRepository clientEntityRepository;
    private final DealershipManagerEntityRepository dealershipManagerEntityRepository;

    public AuthentificationRepositoryAdapter(ClientEntityRepository clientEntityRepository,
                                             DealershipManagerEntityRepository dealershipManagerEntityRepository) {
        this.clientEntityRepository = clientEntityRepository;
        this.dealershipManagerEntityRepository = dealershipManagerEntityRepository;
    }

    @Override
    public Optional<UUID> getClientAuthentificationId(UUID clientId) {
        return clientEntityRepository.findByIdAndRemovedFalse(clientId).map(ClientEntity::getKeycloakId);
    }

    @Override
    public Optional<Client> getClientByAuthentificationId(UUID authId) {
        return clientEntityRepository.findByKeycloakId(authId).map(ClientEntity::toDomain);
    }

    @Override
    public Optional<DealershipManager> getDealershipManagerByAuthentificationId(UUID authId) {
        return dealershipManagerEntityRepository.findByKeycloakId(authId).map(DealershipManagerEntity::toDomain);
    }
}
