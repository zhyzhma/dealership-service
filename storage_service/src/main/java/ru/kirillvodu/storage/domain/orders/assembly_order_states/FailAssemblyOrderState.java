package ru.kirillvodu.storage.domain.orders.assembly_order_states;

import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.exceptions.InvalidStateOperationException;
import ru.kirillvodu.storage.domain.orders.AssemblyOrderContext;

public class FailAssemblyOrderState implements AssemblyOrderState {

    @Override
    public AssemblyOrderStatus getStatus() {
        return AssemblyOrderStatus.FAIL;
    }

    @Override
    public void assemble(AssemblyOrderContext context) {
        throw InvalidStateOperationException.invalidTransition("FAIL", "ASSEMBLED");
    }

    @Override
    public void fail(AssemblyOrderContext context) {
        throw InvalidStateOperationException.invalidTransition("FAIL", "FAIL");
    }
}
