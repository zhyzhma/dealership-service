package ru.kirillvodu.storage.application.mappers;

import org.springframework.stereotype.Component;
import ru.kirillvodu.storage.domain.value_objects.Money;

import java.math.BigDecimal;

@Component
public class ValueObjectMapper {
    BigDecimal bigDecimalFromMoney(Money money) {
        return money.getValue();
    }

    Money moneyFromBigDecimal(BigDecimal value) {
        return new Money(value);
    }
}
