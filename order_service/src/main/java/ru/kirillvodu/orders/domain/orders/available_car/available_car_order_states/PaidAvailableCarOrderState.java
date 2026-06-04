package ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states;

import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.exceptions.InvalidStateOperationException;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderContext;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.domain.value_objects.Money;

public class PaidAvailableCarOrderState implements AvailableCarOrderState {
    @Override
    public AvailableCarOrderStateValue stateValue() {
        return AvailableCarOrderStateValue.PAID;
    }

    @Override
    public void approve(AvailableCarOrderContext context) {
        throw InvalidStateOperationException.availableCarOrderState(
                stateValue(), AvailableCarOrderStateValue.APPROVED);
    }

    @Override
    public void requestPayment(AvailableCarOrderContext context) {
        throw InvalidStateOperationException.availableCarOrderState(
                stateValue(), AvailableCarOrderStateValue.WAITING_FOR_PAYMENT);
    }

    @Override
    public void pay(AvailableCarOrderContext context, Account account, Money price) {
        throw InvalidStateOperationException.availableCarOrderState(
                stateValue(), AvailableCarOrderStateValue.PAID);
    }

    @Override
    public void cancel(AvailableCarOrderContext context) {
        throw InvalidStateOperationException.availableCarOrderState(
                stateValue(), AvailableCarOrderStateValue.CANCELLED);
    }

    @Override
    public void issueRefund(AvailableCarOrderContext context) {
        context.setState(new PendingRefundAvailableCarOrderState());
    }

    @Override
    public void prepareForIssuing(AvailableCarOrderContext context) {
        context.setState(new ReadyForIssuingAvailableCarOrderState());
    }

    @Override
    public void complete(AvailableCarOrderContext context) {
        throw InvalidStateOperationException.availableCarOrderState(
                stateValue(), AvailableCarOrderStateValue.COMPLETED);
    }
}
