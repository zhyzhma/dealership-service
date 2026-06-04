package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.FuelType;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Engine;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.domain.value_objects.Power;
import ru.kirillvodu.orders.domain.value_objects.Volume;
import ru.kirillvodu.orders.infrastructure.persistence.entities.BaseEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CarModelEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "engines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EngineEntity extends BaseEntity {
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "fuel_type", nullable = false, columnDefinition = "fuel_type")
    private FuelType fuelType;

    @Column(name = "volume", nullable = false)
    private Double volume;

    @Column(name = "power", nullable = false)
    private Integer power;

    @ManyToMany
    @JoinTable(
            name = "engine_compatible_models",
            joinColumns = @JoinColumn(name = "engine_id"),
            inverseJoinColumns = @JoinColumn(name = "car_model_id")
    )
    @Builder.Default
    private List<CarModelEntity> compatibleModels = new ArrayList<>();

    public Engine toDomain() {
        List<CarModel> models = compatibleModels.stream()
                .filter(model -> !model.isRemoved())
                .map(CarModelEntity::toDomain)
                .toList();
        return new Engine(getId(), name, new Money(price), models, fuelType, new Volume(volume), new Power(power));
    }

    public static EngineEntity fromDomain(Engine engine, List<CarModelEntity> compatibleModels) {
        EngineEntity entity = EngineEntity.builder()
                .name(engine.name())
                .price(engine.price().getValue())
                .fuelType(engine.fuelType())
                .volume(engine.volume().getValue())
                .power(engine.power().getValue())
                .compatibleModels(compatibleModels)
                .build();
        entity.setId(engine.id());
        entity.setRemoved(false);
        return entity;
    }
}
