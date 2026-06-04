package ru.kirillvodu.orders.domain.car.abstactions;

import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.car.equipment_nodes.EquipmentNode;
import ru.kirillvodu.orders.domain.exceptions.IncompatibleComponentException;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.UUID;

public record CarConfiguration(UUID id,
                               CarModel carModel,
                               Money basePrice,
                               Color color,
                               CarEquipment carEquipment) {
    public CarConfiguration {
        for (EquipmentNode node : carEquipment) {
            if (!node.compatibleModels().contains(carModel)) {
                throw IncompatibleComponentException.withModel(node, carModel);
            }
        }
    }
    public static CarConfiguration create(CarModel carModel,
                                          Money basePrice,
                                          Color color,
                                          CarEquipment carEquipment) {
        return new CarConfiguration(null, carModel, basePrice, color, carEquipment);
    }

    public CarConfiguration withId(UUID id) {
        return new CarConfiguration(id, carModel, basePrice, color, carEquipment);
    }
}
