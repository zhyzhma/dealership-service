package ru.kirillvodu.orders.domain.car.equipment_nodes;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.EquipmentNode;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;
import java.util.UUID;

public record Interior(UUID id,
                       String name,
                       Money price,
                       List<CarModel> compatibleModels
) implements EquipmentNode {
    public static Interior create(String name, Money price, List<CarModel> compatibleModels) {
        return new Interior(null, name, price, compatibleModels);
    }

    public Interior withId(UUID id) {
        return new Interior(id, name, price, compatibleModels);
    }
}
