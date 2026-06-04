package ru.kirillvodu.storage.application.abstactions.repositories;

import ru.kirillvodu.storage.domain.StorageAdmin;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StorageAdminRepository {
    List<StorageAdmin> getAll();
    Optional<StorageAdmin> getById(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    StorageAdmin persist(StorageAdmin admin, UUID keycloakId);
    StorageAdmin update(StorageAdmin storageAdmin);
}
