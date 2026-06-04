package ru.kirillvodu.orders.domain.car.equipment_nodes;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;
import java.util.UUID;

public record SteeringWheel(UUID id,
                            String name,
                            Money price,
                            List<CarModel> compatibleModels
) implements EquipmentNode {
    public static SteeringWheel create(String name, Money price, List<CarModel> compatibleModels) {
        return new SteeringWheel(null, name, price, compatibleModels);
    }

    public SteeringWheel withId(UUID id) {
        return new SteeringWheel(id, name, price, compatibleModels);
    }
}
