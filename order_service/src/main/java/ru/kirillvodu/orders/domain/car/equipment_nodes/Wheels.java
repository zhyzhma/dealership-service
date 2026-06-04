package ru.kirillvodu.orders.domain.car.equipment_nodes;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.EquipmentNode;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;
import java.util.UUID;

public record Wheels(UUID id,
                     String name,
                     Money price,
                     List<CarModel> compatibleModels
) implements EquipmentNode {
    public static Wheels create(String name, Money price, List<CarModel> compatibleModels) {
        return new Wheels(null, name, price, compatibleModels);
    }

    public Wheels withId(UUID id) {
        return new Wheels(id, name, price, compatibleModels);
    }
}
