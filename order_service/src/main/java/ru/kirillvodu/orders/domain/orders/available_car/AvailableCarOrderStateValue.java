package ru.kirillvodu.orders.domain.orders.available_car;

public enum AvailableCarOrderStateValue {
    PLACED,
    APPROVED,
    WAITING_FOR_PAYMENT,
    CANCELLED,
    PAID,
    PENDING_REFUND,
    READY_FOR_ISSUING,
    COMPLETED;
}
