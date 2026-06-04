package ru.kirillvodu.storage.presentation.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import ru.kirillvodu.grpc.car.CarGrpcServiceGrpc;
import ru.kirillvodu.grpc.car.CarProto;
import ru.kirillvodu.grpc.car.GetAllCarsRequest;
import ru.kirillvodu.grpc.car.GetAllCarsResponse;
import ru.kirillvodu.grpc.car.GetCarsByIdsResponse;
import ru.kirillvodu.grpc.car.GetCarByIdRequest;
import ru.kirillvodu.grpc.car.GetCarByIdResponse;
import ru.kirillvodu.grpc.car.GetCarsByIdsRequest;
import ru.kirillvodu.storage.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.storage.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.storage.application.servicies.CarService;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@GrpcService
public class CarGrpcServiceImpl extends CarGrpcServiceGrpc.CarGrpcServiceImplBase {

    private final CarService carService;

    public CarGrpcServiceImpl(CarService carService) {
        this.carService = carService;
    }

    @Override
    public void getAllCars(GetAllCarsRequest request, StreamObserver<GetAllCarsResponse> responseObserver) {
        List<CarReadDTO> cars = carService.getAll();
        GetAllCarsResponse response = GetAllCarsResponse.newBuilder()
                .addAllCars(cars.stream().map(this::toProto).collect(Collectors.toList()))
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getCarById(GetCarByIdRequest request, StreamObserver<GetCarByIdResponse> responseObserver) {
        GetCarByIdResponse.Builder builder = GetCarByIdResponse.newBuilder();
        try {
            CarReadDTO car = carService.getById(UUID.fromString(request.getId()));
            builder.setCar(toProto(car)).setFound(true);
        } catch (ObjectNotFoundException e) {
            builder.setFound(false);
        }
        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getCarsByIds(GetCarsByIdsRequest request, StreamObserver<GetCarsByIdsResponse> responseObserver) {
        Set<UUID> ids = request.getIdsList().stream()
                .map(UUID::fromString)
                .collect(Collectors.toSet());
        List<CarReadDTO> cars = carService.getByIds(ids);
        GetCarsByIdsResponse response = GetCarsByIdsResponse.newBuilder()
                .addAllCars(cars.stream().map(this::toProto).collect(Collectors.toList()))
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private CarProto toProto(CarReadDTO dto) {
        return CarProto.newBuilder()
                .setId(dto.id().toString())
                .setBasePrice(dto.basePrice().toPlainString())
                .setCarModelId(dto.carModel().toString())
                .setColor(dto.color())
                .setEngineId(dto.engineId().toString())
                .setBodyworkId(dto.bodyworkId().toString())
                .setInteriorId(dto.interiorId().toString())
                .setSteeringWheelId(dto.steeringWheelId().toString())
                .setTransmissionId(dto.transmissionId().toString())
                .setWheelsId(dto.wheelsId().toString())
                .setReserved(dto.reserved())
                .build();
    }
}
