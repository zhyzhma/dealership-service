package ru.kirillvodu.orders.infrastructure.storage.mappers;

import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.infrastructure.persistence.entities.*;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.*;
import ru.kirillvodu.orders.infrastructure.storage.DTO.StorageCarDTO;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class StorageCarMapper {

    private StorageCarMapper() {
    }

    public static List<Car> mapAll(
            List<StorageCarDTO> dtos,
            CarModelEntityRepository modelRepo,
            EngineEntityRepository engineRepo,
            BodyworkEntityRepository bodyworkRepo,
            InteriorEntityRepository interiorRepo,
            SteeringWheelEntityRepository steeringWheelRepo,
            TransmissionEntityRepository transmissionRepo,
            WheelsEntityRepository wheelsRepo
    ) {
        if (dtos == null || dtos.isEmpty()) {
            return List.of();
        }

        Set<UUID> modelIds = collectIds(dtos, StorageCarDTO::model);
        Set<UUID> engineIds = collectIds(dtos, StorageCarDTO::engineId);
        Set<UUID> bodyworkIds = collectIds(dtos, StorageCarDTO::bodyworkId);
        Set<UUID> interiorIds = collectIds(dtos, StorageCarDTO::interiorId);
        Set<UUID> steeringWheelIds = collectIds(dtos, StorageCarDTO::steeringWheelId);
        Set<UUID> transmissionIds = collectIds(dtos, StorageCarDTO::transmissionId);
        Set<UUID> wheelsIds = collectIds(dtos, StorageCarDTO::wheelsId);

        Map<UUID, CarModelEntity> models = toMap(modelRepo.findAllById(modelIds));
        Map<UUID, EngineEntity> engines = toMap(engineRepo.findAllByIdInAndRemovedFalse(engineIds));
        Map<UUID, BodyworkEntity> bodyworks = toMap(bodyworkRepo.findAllByIdInAndRemovedFalse(bodyworkIds));
        Map<UUID, InteriorEntity> interiors = toMap(interiorRepo.findAllByIdInAndRemovedFalse(interiorIds));
        Map<UUID, SteeringWheelEntity> steeringWheels = toMap(steeringWheelRepo.findAllByIdInAndRemovedFalse(steeringWheelIds));
        Map<UUID, TransmissionEntity> transmissions = toMap(transmissionRepo.findAllByIdInAndRemovedFalse(transmissionIds));
        Map<UUID, WheelsEntity> wheels = toMap(wheelsRepo.findAllByIdInAndRemovedFalse(wheelsIds));

        List<Car> result = new ArrayList<>(dtos.size());
        for (StorageCarDTO dto : dtos) {
            EngineEntity engine = engines.get(dto.engineId());
            BodyworkEntity bodywork = bodyworks.get(dto.bodyworkId());
            InteriorEntity interior = interiors.get(dto.interiorId());
            SteeringWheelEntity steeringWheel = steeringWheels.get(dto.steeringWheelId());
            TransmissionEntity transmission = transmissions.get(dto.transmissionId());
            WheelsEntity wheel = wheels.get(dto.wheelsId());
            CarModelEntity model = models.get(dto.model());

            if (engine == null || bodywork == null || interior == null
                    || steeringWheel == null || transmission == null
                    || wheel == null || model == null) {
                continue;
            }

            CarEquipment equipment = new CarEquipment(
                    engine.toDomain(),
                    bodywork.toDomain(),
                    interior.toDomain(),
                    steeringWheel.toDomain(),
                    transmission.toDomain(),
                    wheel.toDomain()
            );

            Car car = new Car(
                    dto.id(),
                    new Money(dto.price()),
                    model.toDomain(),
                    Color.fromString(dto.color()),
                    equipment
            );
            result.add(car);
        }
        return Collections.unmodifiableList(result);
    }

    public static Optional<Car> mapOne(
            StorageCarDTO dto,
            CarModelEntityRepository modelRepo,
            EngineEntityRepository engineRepo,
            BodyworkEntityRepository bodyworkRepo,
            InteriorEntityRepository interiorRepo,
            SteeringWheelEntityRepository steeringWheelRepo,
            TransmissionEntityRepository transmissionRepo,
            WheelsEntityRepository wheelsRepo
    ) {
        return mapAll(
                List.of(dto),
                modelRepo, engineRepo, bodyworkRepo,
                interiorRepo, steeringWheelRepo, transmissionRepo, wheelsRepo
        ).stream().findFirst();
    }

    private static <T> Set<UUID> collectIds(List<T> list, Function<T, UUID> idExtractor) {
        return list.stream()
                .map(idExtractor)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private static <E extends BaseEntity>
    Map<UUID, E> toMap(List<E> entities) {
        return entities.stream()
                .collect(Collectors.toMap(
                        BaseEntity::getId,
                        Function.identity()
                ));
    }
}
