package ru.kirillvodu.orders.domain.orders.custom_car.custom_car_order_states;

import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderContext;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;

public interface CustomCarOrderState {
    CustomCarOrderStateValue stateValue();

    void approve(CustomCarOrderContext context);
    void requestPayment(CustomCarOrderContext context);
    void pay(CustomCarOrderContext context, Account account, Money price);
    void cancel(CustomCarOrderContext context);
    void issueRefund(CustomCarOrderContext context);
    void requestDelivery(CustomCarOrderContext context);
    void prepareForIssuing(CustomCarOrderContext context);
    void complete(CustomCarOrderContext context);

    static CustomCarOrderState from(CustomCarOrderStateValue value) {
        return switch (value) {
            case PLACED -> new PlacedCustomCarOrderState();
            case APPROVED -> new ApprovedCustomCarOrderState();
            case WAITING_FOR_PAYMENT -> new WaitingForPaymentCustomCarOrderState();
            case CANCELLED -> new CancelledCustomCarOrderState();
            case PAID -> new PaidCustomCarOrderState();
            case PENDING_REFUND -> new PendingRefundCustomCarOrderState();
            case WAITING_FOR_DELIVERY -> new WaitingForDeliveryCustomCarOrderState();
            case READY_FOR_ISSUING -> new ReadyForIssuingCustomCarOrderState();
            case COMPLETED -> new CompletedCustomCarOrderState();
        };
    }
}
