package ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states;

import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderContext;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states.ApprovedAvailableCarOrderState;
import ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states.PaidAvailableCarOrderState;
import ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states.PlacedAvailableCarOrderState;
import ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states.WaitingForPaymentAvailableCarOrderState;
import ru.kirillvodu.orders.domain.value_objects.Money;

public interface AvailableCarOrderState {
    AvailableCarOrderStateValue stateValue();

    void approve(AvailableCarOrderContext context);
    void requestPayment(AvailableCarOrderContext context);
    void pay(AvailableCarOrderContext context, Account account, Money price);
    void cancel(AvailableCarOrderContext context);
    void issueRefund(AvailableCarOrderContext context);
    void prepareForIssuing(AvailableCarOrderContext context);
    void complete(AvailableCarOrderContext context);

    static AvailableCarOrderState from(AvailableCarOrderStateValue value) {
        return switch (value) {
            case PLACED -> new PlacedAvailableCarOrderState();
            case APPROVED -> new ApprovedAvailableCarOrderState();
            case WAITING_FOR_PAYMENT -> new WaitingForPaymentAvailableCarOrderState();
            case CANCELLED -> new CancelledAvailableCarOrderState();
            case PAID -> new PaidAvailableCarOrderState();
            case PENDING_REFUND -> new PendingRefundAvailableCarOrderState();
            case READY_FOR_ISSUING -> new ReadyForIssuingAvailableCarOrderState();
            case COMPLETED -> new CompletedAvailableCarOrderState();
        };
    }
}
