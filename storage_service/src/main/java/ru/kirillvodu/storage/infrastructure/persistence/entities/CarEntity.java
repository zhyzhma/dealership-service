package ru.kirillvodu.storage.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.kirillvodu.storage.domain.Car;
import ru.kirillvodu.storage.domain.enums.Color;
import ru.kirillvodu.storage.domain.value_objects.Money;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "cars")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarEntity extends BaseEntity {
    @Column(name = "base_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "car_model_id", nullable = false)
    private UUID carModel;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "color", nullable = false, columnDefinition = "color_type")
    private Color color;

    @Column(name = "engine_id", nullable = false)
    private UUID engine;

    @Column(name = "bodywork_id", nullable = false)
    private UUID bodywork;

    @Column(name = "interior_id", nullable = false)
    private UUID interior;

    @Column(name = "steering_wheel_id", nullable = false)
    private UUID steeringWheel;

    @Column(name = "transmission_id", nullable = false)
    private UUID transmission;

    @Column(name = "wheels_id", nullable = false)
    private UUID wheels;

    @Builder.Default
    private boolean reserved = false;

    public Car toDomain() {
        return new Car(
                getId(),
                new Money(basePrice),
                carModel,
                color,
                engine,
                bodywork,
                interior,
                steeringWheel,
                transmission,
                wheels,
                reserved
        );
    }

    public static CarEntity fromDomain(Car car) {
        CarEntity entity = CarEntity.builder()
                .basePrice(car.basePrice().getValue())
                .carModel(car.carModel())
                .color(car.color())
                .engine(car.engineId())
                .bodywork(car.bodyworkId())
                .interior(car.interiorId())
                .steeringWheel(car.steeringWheelId())
                .transmission(car.transmissionId())
                .wheels(car.wheelsId())
                .build();
        entity.setId(car.id());
        entity.setRemoved(false);
        return entity;
    }
}
