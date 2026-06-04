package ru.kirillvodu.storage.domain.orders.assembly_order_states;

import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.orders.AssemblyOrderContext;

public interface AssemblyOrderState {
    AssemblyOrderStatus getStatus();

    void assemble(AssemblyOrderContext context);

    void fail(AssemblyOrderContext context);

    static AssemblyOrderState from(AssemblyOrderStatus value) {
        return switch (value) {
            case CREATED -> new CreatedAssemblyOrderState();
            case ASSEMBLED ->  new AssembledAssemblyOrderState();
            case FAIL -> new FailAssemblyOrderState();
        };
    }
}
