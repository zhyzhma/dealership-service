package ru.kirillvodu.orders.domain.orders.custom_car;

public enum CustomCarOrderStateValue {
    PLACED,
    APPROVED,
    WAITING_FOR_PAYMENT,
    CANCELLED,
    PAID,
    PENDING_REFUND,
    WAITING_FOR_DELIVERY,
    READY_FOR_ISSUING,
    COMPLETED
}
