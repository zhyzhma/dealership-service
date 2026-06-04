package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.CustomCarOrderRepository;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrder;
import ru.kirillvodu.orders.infrastructure.persistence.entities.CustomCarOrderEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CustomCarOrderRepositoryAdapter implements CustomCarOrderRepository {

    private final CustomCarOrderEntityRepository repository;
    private final ClientEntityRepository clientRepository;
    private final DealershipManagerEntityRepository managerRepository;
    private final CarModelEntityRepository carModelRepository;
    private final EngineEntityRepository engineRepository;
    private final BodyworkEntityRepository bodyworkRepository;
    private final InteriorEntityRepository interiorRepository;
    private final SteeringWheelEntityRepository steeringWheelRepository;
    private final TransmissionEntityRepository transmissionRepository;
    private final WheelsEntityRepository wheelsRepository;

    public CustomCarOrderRepositoryAdapter(
            CustomCarOrderEntityRepository repository,
            ClientEntityRepository clientRepository,
            DealershipManagerEntityRepository managerRepository,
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
        this.carModelRepository = carModelRepository;
        this.engineRepository = engineRepository;
        this.bodyworkRepository = bodyworkRepository;
        this.interiorRepository = interiorRepository;
        this.steeringWheelRepository = steeringWheelRepository;
        this.transmissionRepository = transmissionRepository;
        this.wheelsRepository = wheelsRepository;
    }

    @Override
    public List<CustomCarOrder> getAll() {
        return repository.findAllByRemovedFalse().stream()
                .map(CustomCarOrderEntity::toDomain)
                .toList();
    }

    @Override
    public List<CustomCarOrder> getByClientId(UUID clientId) {
        return repository.findByClientIdAndRemovedFalse(clientId).stream()
                .map(CustomCarOrderEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<CustomCarOrder> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id)
                .map(CustomCarOrderEntity::toDomain);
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
        List<CustomCarOrderEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public CustomCarOrder save(CustomCarOrder order) {
        Car car = order.getCar();
        UUID modelId = car.model().id();
        UUID engineId = car.equipment().engine().id();
        UUID bodyworkId = car.equipment().bodywork().id();
        UUID interiorId = car.equipment().interior().id();
        UUID steeringWheelId = car.equipment().steeringWheel().id();
        UUID transmissionId = car.equipment().transmission().id();
        UUID wheelsId = car.equipment().wheels().id();

        CustomCarOrderEntity entity = repository.save(CustomCarOrderEntity.fromDomain(
                order,
                AdapterSupport.resolveClient(order.getClient(), clientRepository),
                AdapterSupport.resolveManager(order.getManager(), managerRepository),
                carModelRepository.findById(modelId)
                        .orElseThrow(() -> new IllegalStateException("CarModel not found: " + modelId)),
                engineRepository.findByIdAndRemovedFalse(engineId)
                        .orElseThrow(() -> new IllegalStateException("Engine not found: " + engineId)),
                bodyworkRepository.findByIdAndRemovedFalse(bodyworkId)
                        .orElseThrow(() -> new IllegalStateException("Bodywork not found: " + bodyworkId)),
                interiorRepository.findByIdAndRemovedFalse(interiorId)
                        .orElseThrow(() -> new IllegalStateException("Interior not found: " + interiorId)),
                steeringWheelRepository.findByIdAndRemovedFalse(steeringWheelId)
                        .orElseThrow(() -> new IllegalStateException("SteeringWheel not found: " + steeringWheelId)),
                transmissionRepository.findByIdAndRemovedFalse(transmissionId)
                        .orElseThrow(() -> new IllegalStateException("Transmission not found: " + transmissionId)),
                wheelsRepository.findByIdAndRemovedFalse(wheelsId)
                        .orElseThrow(() -> new IllegalStateException("Wheels not found: " + wheelsId))
        ));
        return entity.toDomain();
    }
}
