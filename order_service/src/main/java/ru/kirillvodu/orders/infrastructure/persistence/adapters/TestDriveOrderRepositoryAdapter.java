package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.TestDriveOrderRepository;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.TestDriveOrder;
import ru.kirillvodu.orders.infrastructure.storage.mappers.StorageCarMapper;
import ru.kirillvodu.orders.infrastructure.storage.clients.StorageServiceClient;
import ru.kirillvodu.orders.infrastructure.persistence.entities.TestDriveOrderEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.*;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class TestDriveOrderRepositoryAdapter implements TestDriveOrderRepository {

    private final TestDriveOrderEntityRepository repository;
    private final ClientEntityRepository clientRepository;
    private final StorageServiceClient storageClient;
    private final CarModelEntityRepository carModelRepository;
    private final EngineEntityRepository engineRepository;
    private final BodyworkEntityRepository bodyworkRepository;
    private final InteriorEntityRepository interiorRepository;
    private final SteeringWheelEntityRepository steeringWheelRepository;
    private final TransmissionEntityRepository transmissionRepository;
    private final WheelsEntityRepository wheelsRepository;

    public TestDriveOrderRepositoryAdapter(
            TestDriveOrderEntityRepository repository,
            ClientEntityRepository clientRepository,
            StorageServiceClient storageClient,
            CarModelEntityRepository carModelRepository,
            EngineEntityRepository engineRepository,
            BodyworkEntityRepository bodyworkRepository,
            InteriorEntityRepository interiorRepository,
            SteeringWheelEntityRepository steeringWheelRepository,
            TransmissionEntityRepository transmissionRepository,
            WheelsEntityRepository wheelsRepository
    ) {
        this.repository = repository;
        this.clientRepository = clientRepository;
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
    public List<TestDriveOrder> getAll() {
        List<TestDriveOrderEntity> entities = repository.findAllByRemovedFalse();
        Map<UUID, Car> carMap = fetchCarsForEntities(entities);
        return entities.stream()
                .filter(e -> carMap.containsKey(e.getCar()))
                .map(e -> e.toDomain(carMap.get(e.getCar())))
                .toList();
    }

    @Override
    public Optional<TestDriveOrder> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id)
                .flatMap(entity -> storageClient.getCarById(entity.getCar())
                        .flatMap(dto -> StorageCarMapper.mapOne(dto,
                                carModelRepository, engineRepository, bodyworkRepository,
                                interiorRepository, steeringWheelRepository,
                                transmissionRepository, wheelsRepository))
                        .map(entity::toDomain));
    }

    @Override
    public List<TestDriveOrder> getByClientId(UUID clientId) {
        List<TestDriveOrderEntity> entities = repository.findAllByClientIdAndRemovedFalse(clientId);
        Map<UUID, Car> carMap = fetchCarsForEntities(entities);
        return entities.stream()
                .filter(e -> carMap.containsKey(e.getCar()))
                .map(e -> e.toDomain(carMap.get(e.getCar())))
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        repository.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            repository.save(entity);
        });
    }

    @Override
    public void deleteAll() {
        List<TestDriveOrderEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public TestDriveOrder save(TestDriveOrder order) {
        TestDriveOrderEntity entity = repository.save(TestDriveOrderEntity.fromDomain(
                order,
                AdapterSupport.resolveClient(order.client(), clientRepository)
        ));
        return entity.toDomain(order.car());
    }

    private Map<UUID, Car> fetchCarsForEntities(List<TestDriveOrderEntity> entities) {
        Set<UUID> carIds = entities.stream()
                .map(TestDriveOrderEntity::getCar)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (carIds.isEmpty()) {
            return Map.of();
        }
        List<Car> cars = StorageCarMapper.mapAll(
                storageClient.getCarsByIds(carIds),
                carModelRepository, engineRepository, bodyworkRepository,
                interiorRepository, steeringWheelRepository,
                transmissionRepository, wheelsRepository
        );
        return cars.stream().collect(Collectors.toMap(Car::id, c -> c));
    }
}
