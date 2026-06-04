package ru.kirillvodu.orders.domain.orders.available_car;

import lombok.Getter;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.exceptions.PermissionException;
import ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states.AvailableCarOrderState;
import ru.kirillvodu.orders.domain.orders.available_car.available_car_order_states.PlacedAvailableCarOrderState;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.UUID;

public class AvailableCarOrder {
    @Getter
    private final UUID id;
    @Getter
    private final Client client;
    @Getter
    private final Car car;
    @Getter
    private final DealershipManager manager;
    private final AvailableCarOrderContext context;

    private AvailableCarOrder(UUID id, Client client, Car car, DealershipManager manager, AvailableCarOrderState state) {
        this.id = id;
        this.client = client;
        this.car = car;
        this.manager = manager;
        this.context = new AvailableCarOrderContext(state);
    }

    public AvailableCarOrder(Client client, Car car, DealershipManager manager) {
        this.id = null;
        this.client = client;
        this.car = car;
        this.manager = manager;
        this.context = new AvailableCarOrderContext(new PlacedAvailableCarOrderState());
    }

    public static AvailableCarOrder reconstruct(UUID id, Client client, Car car, DealershipManager manager, AvailableCarOrderState state) {
        return new AvailableCarOrder(id, client, car, manager, state);
    }

    public AvailableCarOrderStateValue getStateValue() {
        return context.getStateValue();
    }

    public void approve(DealershipManager manager) {
        checkManager(manager, AvailableCarOrderStateValue.APPROVED);
        context.approve();
    }

    public void requestPayment(DealershipManager manager) {
        checkManager(manager, AvailableCarOrderStateValue.WAITING_FOR_PAYMENT);
        context.requestPayment();
    }

    public void pay(Client client) {
        checkClient(client, AvailableCarOrderStateValue.PAID);
        context.pay(client.account(), car.totalPrice());
    }

    public void cancel(Client client) {
        checkClient(client, AvailableCarOrderStateValue.CANCELLED);
        context.cancel();
    }

    public void cancel(DealershipManager manager) {
        checkManager(manager, AvailableCarOrderStateValue.CANCELLED);
        context.cancel();
    }

    public void issueRefund(DealershipManager manager) {
        checkManager(manager, AvailableCarOrderStateValue.PENDING_REFUND);
        context.issueRefund();
    }

    public void prepareForIssuing(DealershipManager manager) {
        checkManager(manager, AvailableCarOrderStateValue.READY_FOR_ISSUING);
        context.prepareForIssuing();
    }

    public void complete(DealershipManager manager) {
        checkManager(manager, AvailableCarOrderStateValue.COMPLETED);
        context.complete();
    }

    private void checkManager(DealershipManager manager, AvailableCarOrderStateValue state) {
        if (manager.id() != this.manager.id()) {
            throw PermissionException.availableCarOrder(state);
        }
    }

    private void checkClient(Client client, AvailableCarOrderStateValue state) {
        if (client.id() != this.client.id()) {
            throw PermissionException.availableCarOrder(state);
        }
    }
}
