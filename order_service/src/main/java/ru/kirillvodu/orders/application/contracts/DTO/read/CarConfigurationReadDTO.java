package ru.kirillvodu.orders.application.contracts.DTO.read;

import java.math.BigDecimal;
import java.util.UUID;

public record CarConfigurationReadDTO(
        UUID id,
        CarModelReadDTO carModel,
        BigDecimal basePrice,
        String color,
        EngineReadDTO engine,
        BodyworkReadDTO bodywork,
        InteriorReadDTO interior,
        SteeringWheelReadDTO steeringWheel,
        TransmissionReadDTO transmission,
        WheelsReadDTO wheels) {
}
