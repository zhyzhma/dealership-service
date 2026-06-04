package ru.kirillvodu.orders.domain.orders.available_car;

import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states.AvailableCarOrderState;
import ru.kirillvodu.orders.domain.value_objects.Money;

public class AvailableCarOrderContext {
    private AvailableCarOrderState state;

    public AvailableCarOrderContext(AvailableCarOrderState state) {
        this.state = state;
    }

    public AvailableCarOrderStateValue getStateValue() {
        return state.stateValue();
    }

    public void setState(AvailableCarOrderState state) {
        this.state = state;
    }

    public void approve() {
        state.approve(this);
    }

    public void requestPayment() {
        state.requestPayment(this);
    }

    public void pay(Account account, Money price) {
        state.pay(this, account, price);
    }

    public void cancel() {
        state.cancel(this);
    }

    public void issueRefund() {
        state.issueRefund(this);
    }

    public void prepareForIssuing() {
        state.prepareForIssuing(this);
    }

    public void complete() {
        state.complete(this);
    }
}
