package ru.kirillvodu.orders.domain.car.equipment_nodes;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.BodyworkType;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;
import java.util.UUID;

public record Bodywork(UUID id,
                       String name,
                       Money price,
                       List<CarModel> compatibleModels,
                       BodyworkType bodyworkType
) implements EquipmentNode {
    public static Bodywork create(String name, Money price, List<CarModel> compatibleModels, BodyworkType bodyworkType) {
        return new Bodywork(null, name, price, compatibleModels, bodyworkType);
    }

    public Bodywork withId(UUID id) {
        return new Bodywork(id, name, price, compatibleModels, bodyworkType);
    }
}
