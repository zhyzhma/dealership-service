package ru.kirillvodu.orders.domain.users;

import java.util.UUID;

public record DealershipManager(UUID id) {
    public static DealershipManager create() {
        return new DealershipManager(null);
    }

    public DealershipManager withId(UUID id) {
        return new DealershipManager(id);
    }
}
