package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DealershipManagerRepository {
    List<DealershipManager> getAll();
    Optional<DealershipManager> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    DealershipManager persist(DealershipManager manager, UUID keycloakId);
    DealershipManager update(DealershipManager manager);
}
