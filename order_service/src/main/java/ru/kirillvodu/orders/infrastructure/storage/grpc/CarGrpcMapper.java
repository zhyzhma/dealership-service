package ru.kirillvodu.orders.infrastructure.storage.grpc;

import ru.kirillvodu.grpc.car.CarProto;
import ru.kirillvodu.orders.infrastructure.storage.DTO.StorageCarDTO;

import java.math.BigDecimal;
import java.util.UUID;

public final class CarGrpcMapper {

    private CarGrpcMapper() {}

    public static StorageCarDTO toDto(CarProto proto) {
        return new StorageCarDTO(
                UUID.fromString(proto.getId()),
                new BigDecimal(proto.getBasePrice()),
                UUID.fromString(proto.getCarModelId()),
                proto.getColor(),
                UUID.fromString(proto.getEngineId()),
                UUID.fromString(proto.getBodyworkId()),
                UUID.fromString(proto.getInteriorId()),
                UUID.fromString(proto.getSteeringWheelId()),
                UUID.fromString(proto.getTransmissionId()),
                UUID.fromString(proto.getWheelsId())
        );
    }
}
