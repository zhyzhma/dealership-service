package ru.kirillvodu.storage.domain.exceptions;

public class EquipmentNodeException extends DomainException {
    private EquipmentNodeException(String message) {
        super(message);
    }

    public static EquipmentNodeException ReservedMoreThenInStorage() {
        return new EquipmentNodeException("Reserved number is bigger than in storage");
    }
}
