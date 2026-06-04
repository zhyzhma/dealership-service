package ru.kirillvodu.orders.domain.orders.custom_car;

import lombok.Getter;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.exceptions.PermissionException;
import ru.kirillvodu.orders.domain.orders.custom_car.custom_car_order_states.CustomCarOrderState;
import ru.kirillvodu.orders.domain.orders.custom_car.custom_car_order_states.PlacedCustomCarOrderState;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.List;
import java.util.UUID;

public class CustomCarOrder {
    @Getter
    private final UUID id;
    @Getter
    private final Client client;
    @Getter
    private final Car car;
    @Getter
    private final DealershipManager manager;
    private final CustomCarOrderContext context;

    private CustomCarOrder(UUID id, Client client, Car car, DealershipManager manager, CustomCarOrderState state) {
        this.id = id;
        this.client = client;
        this.car = car;
        this.manager = manager;
        this.context = new CustomCarOrderContext(state);
    }

    public CustomCarOrder(Client client, Car car, DealershipManager manager) {
        this.id = null;
        this.client = client;
        this.car = car;
        this.manager = manager;
        this.context = new CustomCarOrderContext(new PlacedCustomCarOrderState());
    }

    public static CustomCarOrder reconstruct(UUID id, Client client, Car car, DealershipManager manager, CustomCarOrderState state) {
        return new CustomCarOrder(id, client, car, manager, state);
    }

    public CustomCarOrderStateValue getStateValue() {
        return context.getStateValue();
    }

    public void approve() {
        context.approve();
    }

    public void requestPayment(DealershipManager manager) {
        checkManager(manager, CustomCarOrderStateValue.WAITING_FOR_PAYMENT);
        context.requestPayment();
    }

    public void pay(Client client) {
        checkClient(client, CustomCarOrderStateValue.PAID);
        context.pay(client.account(), car.totalPrice());
    }

    public void cancel(Client client) {
        checkClient(client, CustomCarOrderStateValue.CANCELLED);
        context.cancel();
    }

    public void cancel(DealershipManager manager) {
        checkManager(manager, CustomCarOrderStateValue.CANCELLED);
        context.cancel();
    }

    public void issueRefund(DealershipManager manager) {
        checkManager(manager, CustomCarOrderStateValue.PENDING_REFUND);
        context.issueRefund();
    }

    public void prepareForIssuing(DealershipManager manager) {
        checkManager(manager, CustomCarOrderStateValue.READY_FOR_ISSUING);
        context.prepareForIssuing();
    }

    public void complete(DealershipManager manager) {
        checkManager(manager, CustomCarOrderStateValue.COMPLETED);
        context.complete();
    }

    public void requestDelivery(DealershipManager manager) {
        checkManager(manager, CustomCarOrderStateValue.WAITING_FOR_DELIVERY);
        context.requestDelivery();
    }

    private void checkManager(DealershipManager manager, CustomCarOrderStateValue state) {
        if (manager.id() != this.manager.id()) {
            throw PermissionException.customCarOrder(state);
        }
    }

    private void checkClient(Client client, CustomCarOrderStateValue state) {
        if (client.id() != this.client.id()) {
            throw PermissionException.customCarOrder(state);
        }
    }
}
