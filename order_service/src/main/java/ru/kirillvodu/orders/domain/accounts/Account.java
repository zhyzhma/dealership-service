package ru.kirillvodu.orders.domain.accounts;

import lombok.Getter;
import ru.kirillvodu.orders.domain.exceptions.InsufficientFundsException;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.math.BigDecimal;

public class Account
{
    @Getter
    private Money balance;

    public Account()
    {
        balance = new Money(new BigDecimal("0.00"));
    }

    public Account(Money balance) {
        this.balance = balance;
    }

    public void Withdraw(Money money) throws InsufficientFundsException
    {
        if (money.compareTo(balance) > 0)
        {
            throw InsufficientFundsException.failedCarPayment();
        }

        balance = balance.subtract(money);
    }

    public void Deposit(Money money)
    {
        balance = balance.add(money);
    }
}