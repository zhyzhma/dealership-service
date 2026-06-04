package ru.kirillvodu.orders.infrastructure.storage.grpc;

import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import ru.kirillvodu.grpc.car.CarGrpcServiceGrpc;
import ru.kirillvodu.grpc.car.GetAllCarsRequest;
import ru.kirillvodu.grpc.car.GetAllCarsResponse;
import ru.kirillvodu.grpc.car.GetCarsByIdsResponse;
import ru.kirillvodu.grpc.car.GetCarByIdRequest;
import ru.kirillvodu.grpc.car.GetCarByIdResponse;
import ru.kirillvodu.grpc.car.GetCarsByIdsRequest;
import org.springframework.context.annotation.Primary;
import ru.kirillvodu.orders.application.exceptions.ResourceUnavailableException;
import ru.kirillvodu.orders.infrastructure.storage.DTO.StorageCarDTO;
import ru.kirillvodu.orders.infrastructure.storage.clients.StorageServiceClient;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Primary
@Component
public class StorageServiceGrpcClient implements StorageServiceClient {

    @GrpcClient("storage-service")
    private CarGrpcServiceGrpc.CarGrpcServiceBlockingStub stub;

    @Override
    public List<StorageCarDTO> getAllCars() {
        try {
            GetAllCarsResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS)
                    .getAllCars(GetAllCarsRequest.newBuilder().build());
            return response.getCarsList().stream()
                    .map(CarGrpcMapper::toDto)
                    .collect(Collectors.toList());
        } catch (StatusRuntimeException e) {
            throw ResourceUnavailableException.unavailable(e.getStatus().getDescription());
        }
    }

    @Override
    public Optional<StorageCarDTO> getCarById(UUID id) {
        try {
            GetCarByIdResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS)
                    .getCarById(GetCarByIdRequest.newBuilder().setId(id.toString()).build());
            if (!response.getFound()) {
                return Optional.empty();
            }
            return Optional.of(CarGrpcMapper.toDto(response.getCar()));
        } catch (StatusRuntimeException e) {
            throw ResourceUnavailableException.unavailable(e.getStatus().getDescription());
        }
    }

    @Override
    public List<StorageCarDTO> getCarsByIds(Set<UUID> ids) {
        try {
            GetCarsByIdsRequest request = GetCarsByIdsRequest.newBuilder()
                    .addAllIds(ids.stream().map(UUID::toString).collect(Collectors.toList()))
                    .build();
            GetCarsByIdsResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS)
                    .getCarsByIds(request);
            return response.getCarsList().stream()
                    .map(CarGrpcMapper::toDto)
                    .collect(Collectors.toList());
        } catch (StatusRuntimeException e) {
            throw ResourceUnavailableException.unavailable(e.getStatus().getDescription());
        }
    }
}
