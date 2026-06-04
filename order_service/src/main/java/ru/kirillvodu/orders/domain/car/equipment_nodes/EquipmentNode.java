package ru.kirillvodu.orders.domain.car.equipment_nodes;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;
import java.util.UUID;

public interface EquipmentNode {
    UUID id();
    String name();
    Money price();
    List<CarModel> compatibleModels();
}
