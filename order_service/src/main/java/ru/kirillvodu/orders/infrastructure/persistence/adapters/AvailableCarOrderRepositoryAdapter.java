package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarOrderRepository;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrder;
import ru.kirillvodu.orders.infrastructure.storage.mappers.StorageCarMapper;
import ru.kirillvodu.orders.infrastructure.storage.clients.StorageServiceClient;
import ru.kirillvodu.orders.infrastructure.persistence.entities.AvailableCarOrderEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.*;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class AvailableCarOrderRepositoryAdapter implements AvailableCarOrderRepository {

    private final AvailableCarOrderEntityRepository repository;
    private final ClientEntityRepository clientRepository;
    private final DealershipManagerEntityRepository managerRepository;
    private final StorageServiceClient storageClient;
    private final CarModelEntityRepository carModelRepository;
    private final EngineEntityRepository engineRepository;
    private final BodyworkEntityRepository bodyworkRepository;
    private final InteriorEntityRepository interiorRepository;
    private final SteeringWheelEntityRepository steeringWheelRepository;
    private final TransmissionEntityRepository transmissionRepository;
    private final WheelsEntityRepository wheelsRepository;

    public AvailableCarOrderRepositoryAdapter(
            AvailableCarOrderEntityRepository repository,
            ClientEntityRepository clientRepository,
            DealershipManagerEntityRepository managerRepository,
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
        this.managerRepository = managerRepository;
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
    public List<AvailableCarOrder> getAll() {
        List<AvailableCarOrderEntity> entities = repository.findAllByRemovedFalse();
        Map<UUID, Car> carMap = fetchCarsForEntities(entities);
        return entities.stream()
                .filter(e -> carMap.containsKey(e.getCar()))
                .map(e -> e.toDomain(carMap.get(e.getCar())))
                .toList();
    }

    @Override
    public List<AvailableCarOrder> getByClientId(UUID clientId) {
        List<AvailableCarOrderEntity> entities = repository.findByClientIdAndRemovedFalse(clientId);
        Map<UUID, Car> carMap = fetchCarsForEntities(entities);
        return entities.stream()
                .filter(e -> carMap.containsKey(e.getCar()))
                .map(e -> e.toDomain(carMap.get(e.getCar())))
                .toList();
    }

    @Override
    public Optional<AvailableCarOrder> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id)
                .flatMap(entity -> storageClient.getCarById(entity.getCar())
                        .flatMap(dto -> StorageCarMapper.mapOne(dto,
                                carModelRepository, engineRepository, bodyworkRepository,
                                interiorRepository, steeringWheelRepository,
                                transmissionRepository, wheelsRepository))
                        .map(entity::toDomain));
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
        List<AvailableCarOrderEntity> entities = repository.findAllByRemovedFalse();
        for (AvailableCarOrderEntity entity : entities) {
            entity.setRemoved(true);
        }
        repository.saveAll(entities);
    }

    @Override
    public AvailableCarOrder save(AvailableCarOrder order) {
        AvailableCarOrderEntity entity = repository.save(AvailableCarOrderEntity.fromDomain(
                order,
                AdapterSupport.resolveClient(order.getClient(), clientRepository),
                AdapterSupport.resolveManager(order.getManager(), managerRepository)
        ));
        return entity.toDomain(order.getCar());
    }

    private Map<UUID, Car> fetchCarsForEntities(List<AvailableCarOrderEntity> entities) {
        Set<UUID> carIds = entities.stream()
                .map(AvailableCarOrderEntity::getCar)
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
