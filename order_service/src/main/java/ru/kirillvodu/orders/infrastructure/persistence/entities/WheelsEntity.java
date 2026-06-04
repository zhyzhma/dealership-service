package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Wheels;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CarModelEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wheels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WheelsEntity extends BaseEntity {
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @ManyToMany
    @JoinTable(
            name = "wheels_compatible_models",
            joinColumns = @JoinColumn(name = "wheels_id"),
            inverseJoinColumns = @JoinColumn(name = "car_model_id")
    )
    @Builder.Default
    private List<CarModelEntity> compatibleModels = new ArrayList<>();

    public Wheels toDomain() {
        List<CarModel> models = compatibleModels.stream()
                .filter(model -> !model.isRemoved())
                .map(CarModelEntity::toDomain)
                .toList();
        return new Wheels(getId(), name, new Money(price), models);
    }

    public static WheelsEntity fromDomain(Wheels wheels, List<CarModelEntity> compatibleModels) {
        WheelsEntity entity = WheelsEntity.builder()
                .name(wheels.name())
                .price(wheels.price().getValue())
                .compatibleModels(compatibleModels)
                .build();
        entity.setId(wheels.id());
        entity.setRemoved(false);
        return entity;
    }
}
