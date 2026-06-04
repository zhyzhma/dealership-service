package ru.kirillvodu.orders.domain.exceptions;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.EquipmentNode;
import ru.kirillvodu.orders.domain.exceptions.DomainException;

public class IncompatibleComponentException extends DomainException {
    private IncompatibleComponentException(String message) {
        super(message);
    }

    public static IncompatibleComponentException withModel(EquipmentNode node, CarModel model) {
        return new IncompatibleComponentException(node.name() + " " + node.getClass().getSimpleName()
                + " is incompatible with " + model.brand() + " " + model.modelName() + " model");
    }
}
