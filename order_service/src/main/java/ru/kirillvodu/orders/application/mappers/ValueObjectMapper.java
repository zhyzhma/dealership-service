package ru.kirillvodu.orders.application.mappers;

import org.springframework.stereotype.Component;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.domain.value_objects.Power;
import ru.kirillvodu.orders.domain.value_objects.Volume;

import java.math.BigDecimal;

@Component
public class ValueObjectMapper {
    BigDecimal bigDecimalFromMoney(Money money) {
        return money.getValue();
    }

    Money moneyFromBigDecimal(BigDecimal value) {
        return new Money(value);
    }

    Integer integerFromPower(Power power) {
        return power.getValue();
    }

    Power powerFromInteger(Integer value) {
        return new Power(value);
    }

    Double doubleFromVolume(Volume volume) {
        return volume.getValue();
    }

    Volume volumeFromDouble(Double value) {
        return new Volume(value);
    }
}
