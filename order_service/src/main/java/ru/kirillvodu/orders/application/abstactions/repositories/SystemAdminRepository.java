package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.domain.users.SystemAdmin;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SystemAdminRepository {
    List<SystemAdmin> getAll();
    Optional<SystemAdmin> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    SystemAdmin persist(SystemAdmin systemAdmin, UUID keycloakId);
    SystemAdmin update(SystemAdmin admin);
}
