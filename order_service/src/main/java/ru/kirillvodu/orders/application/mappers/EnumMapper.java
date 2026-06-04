package ru.kirillvodu.orders.application.mappers;

import org.springframework.stereotype.Component;
import ru.kirillvodu.orders.domain.car.enums.*;

@Component
public class EnumMapper {
    Color colorFromString(String value) {
        return Color.fromString(value);
    }

    String stringFromColor(Color value) {
        return value.toString();
    }

    FuelType fuelTypeFromString(String value) {
        return FuelType.fromString(value);
    }

    String stringFromFuelType(FuelType value) {
        return value.toString();
    }

    BodyworkType bodyworkTypeFromString(String value) {
        return BodyworkType.fromString(value);
    }

    String stringFromBodyworkType(BodyworkType value) {
        return value.toString();
    }

    TransmissionBoxType transmissionBoxTypeFromString(String value) {
        return TransmissionBoxType.fromString(value);
    }

    String stringFromTransmissionBoxType(TransmissionBoxType value) {
        return value.toString();
    }

    DriveType driveTypeFromString(String value) {
        return DriveType.fromString(value);
    }

    String stringFromDriveType(DriveType value) {
        return value.toString();
    }
}
