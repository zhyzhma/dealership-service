package ru.kirillvodu.orders.domain.car;

import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.car.equipment_nodes.EquipmentNode;
import ru.kirillvodu.orders.domain.exceptions.IncompatibleComponentException;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.UUID;

public record Car(UUID id,
                  Money basePrice,
                  CarModel model,
                  Color color,
                  CarEquipment equipment
) {
    public Car {
        for (EquipmentNode node : equipment) {
            if (!node.compatibleModels().contains(model)) {
                throw IncompatibleComponentException.withModel(node, model);
            }
        }
    }

    public static Car create(Money basePrice, CarModel model, Color color, CarEquipment equipment) {
        return new Car(null, basePrice, model, color, equipment);
    }

    public Car withId(UUID id) {
        return new Car(id, basePrice, model, color, equipment);
    }

    public Money totalPrice() {
        return equipment.toStream()
                .map(EquipmentNode::price)
                .reduce(basePrice, Money::add);
    }
}
