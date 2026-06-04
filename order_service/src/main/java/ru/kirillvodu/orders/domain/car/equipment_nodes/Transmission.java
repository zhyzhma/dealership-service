package ru.kirillvodu.orders.domain.car.equipment_nodes;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.DriveType;
import ru.kirillvodu.orders.domain.car.enums.TransmissionBoxType;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;
import java.util.UUID;

public record Transmission(UUID id,
                           String name,
                           Money price,
                           List<CarModel> compatibleModels,
                           TransmissionBoxType transmissionBoxType,
                           DriveType driveType
) implements EquipmentNode {
    public static Transmission create(String name, Money price, List<CarModel> compatibleModels, TransmissionBoxType transmissionBoxType, DriveType driveType) {
        return new Transmission(null, name, price, compatibleModels, transmissionBoxType, driveType);
    }

    public Transmission withId(UUID id) {
        return new Transmission(id, name, price, compatibleModels, transmissionBoxType, driveType);
    }
}
