package ru.kirillvodu.orders.domain.orders.custom_car;

import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.custom_car.custom_car_order_states.CustomCarOrderState;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;

public class CustomCarOrderContext {
    private CustomCarOrderState state;

    public CustomCarOrderContext(CustomCarOrderState state) {
        this.state = state;
    }

    public CustomCarOrderStateValue getStateValue() {
        return state.stateValue();
    }

    public void setState(CustomCarOrderState state) {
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

    public void complete() {state.complete(this);
    }

    public void requestDelivery() { state.requestDelivery(this); }
}
