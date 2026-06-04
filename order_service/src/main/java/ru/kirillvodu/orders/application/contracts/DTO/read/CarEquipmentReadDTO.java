package ru.kirillvodu.orders.application.contracts.DTO.read;

public record CarEquipmentReadDTO(
        EngineReadDTO engine,
        BodyworkReadDTO bodywork,
        InteriorReadDTO interior,
        SteeringWheelReadDTO steeringWheel,
        TransmissionReadDTO transmission,
        WheelsReadDTO wheels) {
}
