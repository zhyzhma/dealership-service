package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.SteeringWheel;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CarModelEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "steering_wheels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SteeringWheelEntity extends BaseEntity {
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @ManyToMany
    @JoinTable(
            name = "steering_wheel_compatible_models",
            joinColumns = @JoinColumn(name = "steering_wheel_id"),
            inverseJoinColumns = @JoinColumn(name = "car_model_id")
    )
    @Builder.Default
    private List<CarModelEntity> compatibleModels = new ArrayList<>();

    public SteeringWheel toDomain() {
        List<CarModel> models = compatibleModels.stream()
                .filter(model -> !model.isRemoved())
                .map(CarModelEntity::toDomain)
                .toList();
        return new SteeringWheel(getId(), name, new Money(price), models);
    }

    public static SteeringWheelEntity fromDomain(SteeringWheel steeringWheel, List<CarModelEntity> compatibleModels) {
        SteeringWheelEntity entity = SteeringWheelEntity.builder()
                .name(steeringWheel.name())
                .price(steeringWheel.price().getValue())
                .compatibleModels(compatibleModels)
                .build();
        entity.setId(steeringWheel.id());
        entity.setRemoved(false);
        return entity;
    }
}
