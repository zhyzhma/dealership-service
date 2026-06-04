package ru.kirillvodu.storage.domain.orders.assembly_order_states;

import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.exceptions.InvalidStateOperationException;
import ru.kirillvodu.storage.domain.orders.AssemblyOrderContext;

public class AssembledAssemblyOrderState implements AssemblyOrderState {

    @Override
    public AssemblyOrderStatus getStatus() {
        return AssemblyOrderStatus.ASSEMBLED;
    }

    @Override
    public void assemble(AssemblyOrderContext context) {
        throw InvalidStateOperationException.invalidTransition("ASSEMBLED", "ASSEMBLED");
    }

    @Override
    public void fail(AssemblyOrderContext context) {
        throw InvalidStateOperationException.invalidTransition("ASSEMBLED", "FAIL");
    }
}
