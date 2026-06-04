package ru.kirillvodu.orders.application.abstactions.repositories;

import ru.kirillvodu.orders.domain.orders.TestDriveOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestDriveOrderRepository {
    List<TestDriveOrder> getAll();
    Optional<TestDriveOrder> getById(UUID id);
    List<TestDriveOrder> getByClientId(UUID clientId);
    void deleteById(UUID id);
    void deleteAll();
    TestDriveOrder save(TestDriveOrder order);
}
