package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.BodyworkType;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Bodywork;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CarModelEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bodyworks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BodyworkEntity extends BaseEntity {
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "bodywork_type", nullable = false, columnDefinition = "bodywork_type")
    private BodyworkType bodyworkType;

    @ManyToMany
    @JoinTable(
            name = "bodywork_compatible_models",
            joinColumns = @JoinColumn(name = "bodywork_id"),
            inverseJoinColumns = @JoinColumn(name = "car_model_id")
    )
    @Builder.Default
    private List<CarModelEntity> compatibleModels = new ArrayList<>();

    public Bodywork toDomain() {
        List<CarModel> models = compatibleModels.stream()
                .filter(model -> !model.isRemoved())
                .map(CarModelEntity::toDomain)
                .toList();
        return new Bodywork(getId(), name, new Money(price), models, bodyworkType);
    }

    public static BodyworkEntity fromDomain(Bodywork bodywork, List<CarModelEntity> compatibleModels) {
        BodyworkEntity entity = BodyworkEntity.builder()
                .name(bodywork.name())
                .price(bodywork.price().getValue())
                .bodyworkType(bodywork.bodyworkType())
                .compatibleModels(compatibleModels)
                .build();
        entity.setId(bodywork.id());
        entity.setRemoved(false);
        return entity;
    }
}
