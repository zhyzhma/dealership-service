package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.kirillvodu.orders.domain.car.abstactions.CarConfiguration;
import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.infrastructure.persistence.entities.*;

import java.math.BigDecimal;

@Entity
@Table(name = "basic_configurations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasicConfigurationEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_model_id", nullable = false)
    private CarModelEntity carModel;

    @Column(name = "base_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal basePrice;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "color", nullable = false, columnDefinition = "color_type")
    private Color color;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "engine_id", nullable = false)
    private EngineEntity engine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bodywork_id", nullable = false)
    private BodyworkEntity bodywork;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "interior_id", nullable = false)
    private InteriorEntity interior;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "steering_wheel_id", nullable = false)
    private SteeringWheelEntity steeringWheel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transmission_id", nullable = false)
    private TransmissionEntity transmission;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wheels_id", nullable = false)
    private WheelsEntity wheels;

    public CarConfiguration toDomain() {
        return new CarConfiguration(
                getId(),
                carModel.toDomain(),
                new Money(basePrice),
                color,
                new CarEquipment(engine.toDomain(),
                        bodywork.toDomain(),
                        interior.toDomain(),
                        steeringWheel.toDomain(),
                        transmission.toDomain(),
                        wheels.toDomain())
        );
    }

    public static BasicConfigurationEntity fromDomain(
            CarConfiguration configuration,
            CarModelEntity carModel,
            EngineEntity engine,
            BodyworkEntity bodywork,
            InteriorEntity interior,
            SteeringWheelEntity steeringWheel,
            TransmissionEntity transmission,
            WheelsEntity wheels
    ) {
        BasicConfigurationEntity entity = BasicConfigurationEntity.builder()
                .carModel(carModel)
                .basePrice(configuration.basePrice().getValue())
                .color(configuration.color())
                .engine(engine)
                .bodywork(bodywork)
                .interior(interior)
                .steeringWheel(steeringWheel)
                .transmission(transmission)
                .wheels(wheels)
                .build();
        entity.setId(configuration.id());
        entity.setRemoved(false);
        return entity;
    }
}
