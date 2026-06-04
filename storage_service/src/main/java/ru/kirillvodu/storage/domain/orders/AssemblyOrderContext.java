package ru.kirillvodu.storage.domain.orders;

import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.orders.assembly_order_states.AssemblyOrderState;

public class AssemblyOrderContext {

    private AssemblyOrderState state;

    public AssemblyOrderContext(AssemblyOrderState state) {
        this.state = state;
    }

    public AssemblyOrderStatus getStatus() {
        return state.getStatus();
    }

    public void setState(AssemblyOrderState state) {
        this.state = state;
    }

    public void assemble() {
        state.assemble(this);
    }

    public void fail() {
        state.fail(this);
    }
}
