package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Interior;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CarModelEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "interiors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InteriorEntity extends BaseEntity {
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @ManyToMany
    @JoinTable(
            name = "interior_compatible_models",
            joinColumns = @JoinColumn(name = "interior_id"),
            inverseJoinColumns = @JoinColumn(name = "car_model_id")
    )
    @Builder.Default
    private List<CarModelEntity> compatibleModels = new ArrayList<>();

    public Interior toDomain() {
        List<CarModel> models = compatibleModels.stream()
                .filter(model -> !model.isRemoved())
                .map(CarModelEntity::toDomain)
                .toList();
        return new Interior(getId(), name, new Money(price), models);
    }

    public static InteriorEntity fromDomain(Interior interior, List<CarModelEntity> compatibleModels) {
        InteriorEntity entity = InteriorEntity.builder()
                .name(interior.name())
                .price(interior.price().getValue())
                .compatibleModels(compatibleModels)
                .build();
        entity.setId(interior.id());
        entity.setRemoved(false);
        return entity;
    }
}
