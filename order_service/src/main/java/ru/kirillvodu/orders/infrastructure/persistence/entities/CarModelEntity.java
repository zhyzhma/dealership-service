package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.*;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;

import java.util.List;

@Entity
@Table(name = "car_models",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_car_models_brand_model",
                columnNames = {"brand", "model"}
        ))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarModelEntity extends BaseEntity {
  @Column(name = "brand", nullable = false, length = 100)
  private String brand;

  @Column(name = "model", nullable = false, length = 100)
  private String model;

  public CarModel toDomain() {
    return new CarModel(getId(), brand, model);
  }

  public static CarModelEntity fromDomain(CarModel carModel) {
    CarModelEntity entity = CarModelEntity.builder()
            .brand(carModel.brand())
            .model(carModel.modelName())
            .build();
    entity.setId(carModel.id());
    entity.setRemoved(false);
    return entity;
  }

  public static List<CarModelEntity> fromDomain(List<CarModel> carModels) {
    return carModels.stream().map(CarModelEntity::fromDomain).toList();
  }
}
