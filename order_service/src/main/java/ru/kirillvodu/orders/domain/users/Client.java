package ru.kirillvodu.orders.domain.users;

import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.UUID;

public record Client(UUID id, Account account) {
    public static Client create(Account account) {
        return new Client(null, account);
    }

    public static Client restore(UUID id, Money balance) {
        return new Client(id, new Account(balance));
    }
}
