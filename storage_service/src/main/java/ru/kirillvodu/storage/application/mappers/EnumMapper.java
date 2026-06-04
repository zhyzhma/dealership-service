package ru.kirillvodu.storage.application.mappers;

import org.springframework.stereotype.Component;
import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;
import ru.kirillvodu.storage.domain.enums.Color;

@Component
public class EnumMapper {
    Color colorFromString(String value) {
        return Color.fromString(value);
    }

    String stringFromColor(Color value) {
        return value.toString();
    }

    AssemblyOrderStatus assemblyOrderStatusFromString(String value) {
        return AssemblyOrderStatus.fromString(value);
    }

    String stringFromAssemblyOrderStatus(AssemblyOrderStatus value) {
        return value.toString();
    }
}
