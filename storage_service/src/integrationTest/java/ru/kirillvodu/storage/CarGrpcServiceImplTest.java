package ru.kirillvodu.storage;

import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.kirillvodu.grpc.car.CarProto;
import ru.kirillvodu.grpc.car.GetAllCarsRequest;
import ru.kirillvodu.grpc.car.GetAllCarsResponse;
import ru.kirillvodu.grpc.car.GetCarByIdRequest;
import ru.kirillvodu.grpc.car.GetCarByIdResponse;
import ru.kirillvodu.grpc.car.GetCarsByIdsRequest;
import ru.kirillvodu.storage.domain.enums.Color;
import ru.kirillvodu.storage.infrastructure.persistence.entities.CarEntity;
import ru.kirillvodu.storage.presentation.grpc.CarGrpcServiceImpl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class CarGrpcServiceImplTest extends IntegrationTestBase {

    @Autowired
    private CarGrpcServiceImpl carGrpcService;

    @Test
    void getAllCars_returnsEmptyList_whenNoCarsInDatabase() {
        List<CarProto> captured = new ArrayList<>();
        AtomicBoolean completed = new AtomicBoolean(false);

        carGrpcService.getAllCars(GetAllCarsRequest.newBuilder().build(), new StreamObserver<>() {
            @Override public void onNext(GetAllCarsResponse value) { captured.addAll(value.getCarsList()); }
            @Override public void onError(Throwable t) {}
            @Override public void onCompleted() { completed.set(true); }
        });

        assertThat(captured).isEmpty();
        assertThat(completed).isTrue();
    }

    @Test
    void getAllCars_returnsCars_whenCarsExistInDatabase() {
        CarEntity car = buildCar();
        carRepository.save(car);

        List<CarProto> captured = new ArrayList<>();
        carGrpcService.getAllCars(GetAllCarsRequest.newBuilder().build(), new StreamObserver<>() {
            @Override public void onNext(GetAllCarsResponse value) { captured.addAll(value.getCarsList()); }
            @Override public void onError(Throwable t) {}
            @Override public void onCompleted() {}
        });

        assertThat(captured).hasSize(1);
        assertThat(captured.get(0).getId()).isEqualTo(car.getId().toString());
    }

    @Test
    void getCarById_returnsFound_whenCarExists() {
        CarEntity car = buildCar();
        carRepository.save(car);

        List<GetCarByIdResponse> captured = new ArrayList<>();
        carGrpcService.getCarById(
                GetCarByIdRequest.newBuilder().setId(car.getId().toString()).build(),
                new StreamObserver<>() {
                    @Override public void onNext(GetCarByIdResponse value) { captured.add(value); }
                    @Override public void onError(Throwable t) {}
                    @Override public void onCompleted() {}
                });

        assertThat(captured).hasSize(1);
        assertThat(captured.get(0).getFound()).isTrue();
        assertThat(captured.get(0).getCar().getId()).isEqualTo(car.getId().toString());
    }

    @Test
    void getCarById_returnsNotFound_whenCarDoesNotExist() {
        List<GetCarByIdResponse> captured = new ArrayList<>();
        carGrpcService.getCarById(
                GetCarByIdRequest.newBuilder().setId(UUID.randomUUID().toString()).build(),
                new StreamObserver<>() {
                    @Override public void onNext(GetCarByIdResponse value) { captured.add(value); }
                    @Override public void onError(Throwable t) {}
                    @Override public void onCompleted() {}
                });

        assertThat(captured).hasSize(1);
        assertThat(captured.get(0).getFound()).isFalse();
    }

    @Test
    void getCarsByIds_returnsCars_whenIdsExist() {
        CarEntity car1 = buildCar();
        CarEntity car2 = buildCar();
        carRepository.save(car1);
        carRepository.save(car2);

        List<CarProto> captured = new ArrayList<>();
        GetCarsByIdsRequest request = GetCarsByIdsRequest.newBuilder()
                .addIds(car1.getId().toString())
                .addIds(car2.getId().toString())
                .build();
        carGrpcService.getCarsByIds(request, new StreamObserver<>() {
            @Override public void onNext(GetAllCarsResponse value) { captured.addAll(value.getCarsList()); }
            @Override public void onError(Throwable t) {}
            @Override public void onCompleted() {}
        });

        assertThat(captured).hasSize(2);
    }

    @Test
    void getCarsByIds_returnsEmpty_whenIdsNotFound() {
        List<CarProto> captured = new ArrayList<>();
        GetCarsByIdsRequest request = GetCarsByIdsRequest.newBuilder()
                .addIds(UUID.randomUUID().toString())
                .build();
        carGrpcService.getCarsByIds(request, new StreamObserver<>() {
            @Override public void onNext(GetAllCarsResponse value) { captured.addAll(value.getCarsList()); }
            @Override public void onError(Throwable t) {}
            @Override public void onCompleted() {}
        });

        assertThat(captured).isEmpty();
    }

    private CarEntity buildCar() {
        CarEntity entity = CarEntity.builder()
                .basePrice(BigDecimal.valueOf(20_000))
                .carModel(UUID.randomUUID())
                .color(Color.WHITE)
                .engine(UUID.randomUUID())
                .bodywork(UUID.randomUUID())
                .interior(UUID.randomUUID())
                .steeringWheel(UUID.randomUUID())
                .transmission(UUID.randomUUID())
                .wheels(UUID.randomUUID())
                .build();
        entity.setCreated(Instant.now());
        entity.setUpdated(Instant.now());
        entity.setRemoved(false);
        return entity;
    }
}
