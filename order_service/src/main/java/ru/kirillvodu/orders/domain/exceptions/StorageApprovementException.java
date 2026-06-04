package ru.kirillvodu.orders.domain.exceptions;

import ru.kirillvodu.orders.domain.car.equipment_nodes.EquipmentNode;

public class StorageApprovementException extends DomainException {
    private StorageApprovementException(String message) {
        super(message);
    }

    public static StorageApprovementException noAvailableEquipmentNodes(EquipmentNode node) {
        return new StorageApprovementException(node.name() + " " +
                node.getClass().getSimpleName() + "is not available in the storage :(");
    }
}
