package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.DriveType;
import ru.kirillvodu.orders.domain.car.enums.TransmissionBoxType;
import ru.kirillvodu.orders.domain.car.equipment_nodes.Transmission;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CarModelEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "transmissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransmissionEntity extends BaseEntity {
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "transmission_box_type", nullable = false, columnDefinition = "transmission_box_type")
    private TransmissionBoxType transmissionBoxType;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "drive_type", nullable = false, columnDefinition = "drive_type")
    private DriveType driveType;

    @ManyToMany
    @JoinTable(
            name = "transmission_compatible_models",
            joinColumns = @JoinColumn(name = "transmission_id"),
            inverseJoinColumns = @JoinColumn(name = "car_model_id")
    )
    @Builder.Default
    private List<CarModelEntity> compatibleModels = new ArrayList<>();

    public Transmission toDomain() {
        List<CarModel> models = compatibleModels.stream()
                .filter(model -> !model.isRemoved())
                .map(CarModelEntity::toDomain)
                .toList();
        return new Transmission(getId(), name, new Money(price), models, transmissionBoxType, driveType);
    }

    public static TransmissionEntity fromDomain(Transmission transmission, List<CarModelEntity> compatibleModels) {
        TransmissionEntity entity = TransmissionEntity.builder()
                .name(transmission.name())
                .price(transmission.price().getValue())
                .transmissionBoxType(transmission.transmissionBoxType())
                .driveType(transmission.driveType())
                .compatibleModels(compatibleModels)
                .build();
        entity.setId(transmission.id());
        entity.setRemoved(false);
        return entity;
    }
}
