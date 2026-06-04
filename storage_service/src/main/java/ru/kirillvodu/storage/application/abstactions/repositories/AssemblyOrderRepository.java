package ru.kirillvodu.storage.application.abstactions.repositories;

import ru.kirillvodu.storage.domain.orders.AssemblyOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssemblyOrderRepository {
    List<AssemblyOrder> getAll();
    Optional<AssemblyOrder> getById(UUID id);
    Optional<AssemblyOrder> getByOrderId(UUID orderId);
    void deleteById(UUID id);
    void deleteAll();
    AssemblyOrder save(AssemblyOrder assemblyOrder);
}
