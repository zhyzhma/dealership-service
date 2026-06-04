package ru.kirillvodu.orders.domain.orders;

import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.users.Client;

import java.sql.Timestamp;
import java.util.UUID;

public record TestDriveOrder(UUID id,
                             Client client,
                             Car car,
                             Timestamp startTime) {
    public static TestDriveOrder create(Client client, Car car, Timestamp startTime) {
        return new TestDriveOrder(null, client, car, startTime);
    }

    public TestDriveOrder withId(UUID id) {
        return new TestDriveOrder(id, client, car, startTime);
    }
}
