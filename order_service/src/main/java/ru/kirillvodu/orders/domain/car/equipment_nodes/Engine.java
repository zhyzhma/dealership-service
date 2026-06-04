package ru.kirillvodu.orders.domain.car.equipment_nodes;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.FuelType;
import ru.kirillvodu.orders.domain.car.equipment_nodes.EquipmentNode;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.domain.value_objects.Power;
import ru.kirillvodu.orders.domain.value_objects.Volume;

import java.util.List;
import java.util.UUID;

public record Engine(UUID id,
                     String name,
                     Money price,
                     List<CarModel> compatibleModels,
                     FuelType fuelType,
                     Volume volume,
                     Power power
) implements EquipmentNode {
    public static Engine create(String name, Money price, List<CarModel> compatibleModels, FuelType fuelType, Volume volume, Power power) {
        return new Engine(null, name, price, compatibleModels, fuelType, volume, power);
    }

    public Engine withId(UUID id) {
        return new Engine(id, name, price, compatibleModels, fuelType, volume, power);
    }
}
