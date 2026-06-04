package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.filters.CarFilter;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.*;
import ru.kirillvodu.orders.infrastructure.storage.DTO.StorageCarDTO;
import ru.kirillvodu.orders.infrastructure.storage.clients.StorageServiceClient;
import ru.kirillvodu.orders.infrastructure.storage.mappers.StorageCarMapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AvailableCarRepositoryAdapter implements AvailableCarRepository {

    private final StorageServiceClient storageClient;

    private final CarModelEntityRepository carModelRepository;
    private final EngineEntityRepository engineRepository;
    private final BodyworkEntityRepository bodyworkRepository;
    private final InteriorEntityRepository interiorRepository;
    private final SteeringWheelEntityRepository steeringWheelRepository;
    private final TransmissionEntityRepository transmissionRepository;
    private final WheelsEntityRepository wheelsRepository;

    public AvailableCarRepositoryAdapter(
            StorageServiceClient storageClient,
            CarModelEntityRepository carModelRepository,
            EngineEntityRepository engineRepository,
            BodyworkEntityRepository bodyworkRepository,
            InteriorEntityRepository interiorRepository,
            SteeringWheelEntityRepository steeringWheelRepository,
            TransmissionEntityRepository transmissionRepository,
            WheelsEntityRepository wheelsRepository
    ) {
        this.storageClient = storageClient;
        this.carModelRepository = carModelRepository;
        this.engineRepository = engineRepository;
        this.bodyworkRepository = bodyworkRepository;
        this.interiorRepository = interiorRepository;
        this.steeringWheelRepository = steeringWheelRepository;
        this.transmissionRepository = transmissionRepository;
        this.wheelsRepository = wheelsRepository;
    }

    @Override
    public List<Car> getAll() {
        List<StorageCarDTO> dtos = storageClient.getAllCars();
        return StorageCarMapper.mapAll(dtos, carModelRepository, engineRepository,
                bodyworkRepository, interiorRepository, steeringWheelRepository,
                transmissionRepository, wheelsRepository);
    }

    @Override
    public List<Car> getByFilter(CarFilter filter) {
        return getAll().stream()
                .filter(car -> filter.minPrice().isEmpty() || car.totalPrice().getValue().compareTo(filter.minPrice().get()) >= 0)
                .filter(car -> filter.maxPrice().isEmpty() || car.totalPrice().getValue().compareTo(filter.maxPrice().get()) <= 0)
                .filter(car -> filter.models().isEmpty() || matchesModel(filter.models(), car))
                .filter(car -> filter.bodyworkList().isEmpty() || filter.bodyworkList().contains(car.equipment().bodywork().bodyworkType().name()))
                .filter(car -> filter.fuelTypeList().isEmpty() || filter.fuelTypeList().contains(car.equipment().engine().fuelType().name()))
                .filter(car -> filter.minEnginePower().isEmpty() || car.equipment().engine().power().getValue() >= filter.minEnginePower().get())
                .filter(car -> filter.maxEnginePower().isEmpty() || car.equipment().engine().power().getValue() <= filter.maxEnginePower().get())
                .filter(car -> filter.minEngineVolume().isEmpty() || car.equipment().engine().volume().getValue() >= filter.minEngineVolume().get())
                .filter(car -> filter.maxEngineVolume().isEmpty() || car.equipment().engine().volume().getValue() <= filter.maxEngineVolume().get())
                .filter(car -> filter.transmissionBoxTypeList().isEmpty() || filter.transmissionBoxTypeList().contains(car.equipment().transmission().transmissionBoxType().name()))
                .filter(car -> filter.driveTypeList().isEmpty() || filter.driveTypeList().contains(car.equipment().transmission().driveType().name()))
                .filter(car -> filter.colorList().isEmpty() || filter.colorList().contains(car.color().name()))
                .toList();
    }

    @Override
    public Optional<Car> getById(UUID id) {
        return storageClient.getCarById(id)
                .flatMap(dto -> StorageCarMapper.mapOne(dto, carModelRepository, engineRepository,
                        bodyworkRepository, interiorRepository, steeringWheelRepository,
                        transmissionRepository, wheelsRepository));
    }

    private boolean matchesModel(List<UUID> modelIds, Car car) {
        if (car.model().id() == null) return false;
        return modelIds.contains(car.model().id());
    }
}
