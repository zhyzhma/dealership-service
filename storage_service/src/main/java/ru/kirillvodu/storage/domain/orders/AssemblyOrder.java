package ru.kirillvodu.storage.domain.orders;

import lombok.Getter;
import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.orders.assembly_order_states.*;

import java.util.UUID;

public class AssemblyOrder {
    @Getter
    private final UUID id;
    @Getter
    private final UUID orderId;
    @Getter
    private final String orderType;
    private final AssemblyOrderContext context;

    private AssemblyOrder(UUID id, UUID orderId, String orderType, AssemblyOrderContext context) {
        this.id = id;
        this.orderId = orderId;
        this.orderType = orderType;
        this.context = context;
    }

    public static AssemblyOrder create(UUID orderId, String orderType) {
        return new AssemblyOrder(null, orderId, orderType,
                new AssemblyOrderContext(new CreatedAssemblyOrderState()));
    }

    public static AssemblyOrder reconstruct(UUID id, UUID orderId, String orderType, AssemblyOrderStatus status) {
        return new AssemblyOrder(id, orderId, orderType, new AssemblyOrderContext(AssemblyOrderState.from(status)));
    }

    public AssemblyOrderStatus getStatus() {
        return context.getStatus();
    }

    public void assemble() {
        context.assemble();
    }

    public void fail() {
        context.fail();
    }
}
