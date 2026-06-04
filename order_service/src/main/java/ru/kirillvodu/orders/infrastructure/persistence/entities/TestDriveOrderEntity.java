package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.TestDriveOrder;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;

import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name = "test_drive_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestDriveOrderEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @Column(name = "car_id", nullable = false)
    private UUID car;

    @Column(name = "start_time", nullable = false)
    private Timestamp startTime;

    public TestDriveOrder toDomain(Car car) {
        return new TestDriveOrder(getId(), client.toDomain(), car, startTime);
    }

    public static TestDriveOrderEntity fromDomain(TestDriveOrder order, ClientEntity client) {
        TestDriveOrderEntity entity = TestDriveOrderEntity.builder()
                .client(client)
                .car(order.car().id())
                .startTime(order.startTime())
                .build();
        entity.setId(order.id());
        entity.setRemoved(false);
        return entity;
    }
}
