package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrder;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.custom_car.custom_car_order_states.CustomCarOrderState;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.DealershipManagerEntity;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "custom_car_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomCarOrderEntity extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "client_id", nullable = false)
  private ClientEntity client;

  @Column(name = "base_price", nullable = false, precision = 19, scale = 2)
  private BigDecimal basePrice;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "car_model_id", nullable = false)
  private CarModelEntity carModel;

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

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "manager_id", nullable = false)
  private DealershipManagerEntity manager;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(name = "state", nullable = false, columnDefinition = "custom_car_order_state")
  @Builder.Default
  private CustomCarOrderStateValue state = CustomCarOrderStateValue.PLACED;

  public CustomCarOrder toDomain() {
    return CustomCarOrder.reconstruct(getId(),
            client.toDomain(),
            Car.create(
                    new Money(basePrice),
                    carModel.toDomain(),
                    color,
                    new CarEquipment(
                            engine.toDomain(),
                            bodywork.toDomain(),
                            interior.toDomain(),
                            steeringWheel.toDomain(),
                            transmission.toDomain(),
                            wheels.toDomain()
                    )),
            manager.toDomain(),
            CustomCarOrderState.from(state)
    );
  }

  public static CustomCarOrderEntity fromDomain(
          CustomCarOrder order,
          ClientEntity client,
          DealershipManagerEntity manager,
          CarModelEntity carModel,
          EngineEntity engine,
          BodyworkEntity bodywork,
          InteriorEntity interior,
          SteeringWheelEntity steeringWheel,
          TransmissionEntity transmission,
          WheelsEntity wheels
  ) {
    CustomCarOrderEntity entity = CustomCarOrderEntity.builder()
            .client(client)
            .basePrice(order.getCar().basePrice().getValue())
            .carModel(carModel)
            .color(order.getCar().color())
            .engine(engine)
            .bodywork(bodywork)
            .interior(interior)
            .steeringWheel(steeringWheel)
            .transmission(transmission)
            .wheels(wheels)
            .manager(manager)
            .state(order.getStateValue())
            .build();
    entity.setId(order.getId());
    entity.setRemoved(false);
    return entity;
  }
}
