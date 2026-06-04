package ru.kirillvodu.storage.domain.orders.assembly_order_states;

import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.orders.AssemblyOrderContext;

public class CreatedAssemblyOrderState implements AssemblyOrderState {

    @Override
    public AssemblyOrderStatus getStatus() {
        return AssemblyOrderStatus.CREATED;
    }

    @Override
    public void assemble(AssemblyOrderContext context) {
        context.setState(new AssembledAssemblyOrderState());
    }

    @Override
    public void fail(AssemblyOrderContext context) {
        context.setState(new FailAssemblyOrderState());
    }
}
