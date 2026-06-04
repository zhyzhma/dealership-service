package ru.kirillvodu.orders.domain.orders.custom_car.custom_car_order_states;

import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.exceptions.InvalidStateOperationException;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderContext;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;

public class CompletedCustomCarOrderState implements CustomCarOrderState {
    @Override
    public CustomCarOrderStateValue stateValue() {
        return CustomCarOrderStateValue.COMPLETED;
    }

    @Override
    public void approve(CustomCarOrderContext context) {
        throw InvalidStateOperationException.customCarOrderState(
                stateValue(), CustomCarOrderStateValue.APPROVED);
    }

    @Override
    public void requestPayment(CustomCarOrderContext context) {
        throw InvalidStateOperationException.customCarOrderState(
                stateValue(), CustomCarOrderStateValue.WAITING_FOR_PAYMENT);
    }

    @Override
    public void pay(CustomCarOrderContext context, Account account, Money price) {
        throw InvalidStateOperationException.customCarOrderState(
                stateValue(), CustomCarOrderStateValue.PAID);
    }

    @Override
    public void cancel(CustomCarOrderContext context) {
        throw InvalidStateOperationException.customCarOrderState(
                stateValue(), CustomCarOrderStateValue.CANCELLED);
    }

    @Override
    public void issueRefund(CustomCarOrderContext context) {
        throw InvalidStateOperationException.customCarOrderState(
                stateValue(), CustomCarOrderStateValue.PENDING_REFUND);
    }

    @Override
    public void requestDelivery(CustomCarOrderContext context) {
        throw InvalidStateOperationException.customCarOrderState(
                stateValue(), CustomCarOrderStateValue.WAITING_FOR_DELIVERY);
    }

    @Override
    public void prepareForIssuing(CustomCarOrderContext context) {
        throw InvalidStateOperationException.customCarOrderState(
                stateValue(), CustomCarOrderStateValue.WAITING_FOR_PAYMENT);
    }

    @Override
    public void complete(CustomCarOrderContext context) {
        throw InvalidStateOperationException.customCarOrderState(
                stateValue(), CustomCarOrderStateValue.COMPLETED);
    }
}
