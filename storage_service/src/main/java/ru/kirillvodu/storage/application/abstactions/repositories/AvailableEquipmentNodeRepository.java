package ru.kirillvodu.storage.application.abstactions.repositories;

import ru.kirillvodu.storage.domain.EquipmentNodeQuantity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AvailableEquipmentNodeRepository {
    List<EquipmentNodeQuantity> getAll();
    Optional<EquipmentNodeQuantity> getById(UUID id);
    Optional<EquipmentNodeQuantity> getByNodeId(UUID id);
    void deleteById(UUID id);
    void deleteAll();
    EquipmentNodeQuantity save(EquipmentNodeQuantity equipmentNodeQuantity);
}
