package ru.kirillvodu.storage.infrastructure.kafka.enums;

public enum OrderEventType {
    ORDER_APPROVED,
    ORDER_REJECTED,
    NODES_IN_STORAGE,
    NODES_NOT_IN_STORAGE;

    public String value() {
        return name().toLowerCase().replace('_', '-');
    }
}
