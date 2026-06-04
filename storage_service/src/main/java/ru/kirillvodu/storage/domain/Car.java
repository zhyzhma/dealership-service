package ru.kirillvodu.storage.domain;

import ru.kirillvodu.storage.domain.enums.Color;
import ru.kirillvodu.storage.domain.value_objects.Money;

import java.util.UUID;

public record Car(UUID id,
                  Money basePrice,
                  UUID carModel,
                  Color color,
                  UUID engineId,
                  UUID bodyworkId,
                  UUID interiorId,
                  UUID steeringWheelId,
                  UUID transmissionId,
                  UUID wheelsId,
                  boolean reserved
                  ) {
    public static Car create(Money basePrice,
                                               UUID carModel,
                                               Color color,
                                               UUID engineId,
                                               UUID bodyworkId,
                                               UUID interiorId,
                                               UUID steeringWheelId,
                                               UUID transmissionId,
                                               UUID wheelsId) {
        return new Car(null, basePrice,
                carModel, color, engineId, bodyworkId, interiorId,
                steeringWheelId, transmissionId, wheelsId, false);
    }

    public Car withId(UUID id) {
        return new Car(id, basePrice,
                carModel, color, engineId, bodyworkId, interiorId,
                steeringWheelId, transmissionId, wheelsId, reserved);
    }
}