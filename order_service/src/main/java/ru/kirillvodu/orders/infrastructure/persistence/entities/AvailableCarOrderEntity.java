package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrder;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states.AvailableCarOrderState;

import java.util.UUID;

@Entity
@Table(name = "available_car_orders")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class AvailableCarOrderEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @Column(name = "car_id", nullable = false)
    private UUID car;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manager_id", nullable = false)
    private DealershipManagerEntity manager;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "state", nullable = false, columnDefinition = "available_car_order_state")
    @Builder.Default
    private AvailableCarOrderStateValue state = AvailableCarOrderStateValue.PLACED;

    public AvailableCarOrder toDomain(Car car) {
        return AvailableCarOrder.reconstruct(getId(),
                client.toDomain(),
                car,
                manager.toDomain(),
                AvailableCarOrderState.from(state));
    }

    public static AvailableCarOrderEntity fromDomain(
            AvailableCarOrder order,
            ClientEntity client,
            DealershipManagerEntity manager
    ) {
        AvailableCarOrderEntity entity = AvailableCarOrderEntity.builder()
                .client(client)
                .car(order.getCar().id())
                .manager(manager)
                .state(order.getStateValue())
                .build();
        entity.setId(order.getId());
        entity.setRemoved(false);
        return entity;
    }
}
