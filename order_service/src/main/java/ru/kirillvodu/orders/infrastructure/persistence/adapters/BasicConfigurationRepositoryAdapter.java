package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import org.springframework.stereotype.Repository;
import ru.kirillvodu.orders.application.abstactions.repositories.BasicConfigurationRepository;
import ru.kirillvodu.orders.application.filters.BasicConfigurationFilter;
import ru.kirillvodu.orders.domain.car.abstactions.CarConfiguration;
import ru.kirillvodu.orders.infrastructure.persistence.entities.BasicConfigurationEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.*;
import ru.kirillvodu.orders.infrastructure.persistence.specifications.BasicConfigurationSpecifications;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BasicConfigurationRepositoryAdapter implements BasicConfigurationRepository {
    private final BasicConfigurationEntityRepository repository;
    private final CarModelEntityRepository carModelRepository;
    private final EngineEntityRepository engineRepository;
    private final BodyworkEntityRepository bodyworkRepository;
    private final InteriorEntityRepository interiorRepository;
    private final SteeringWheelEntityRepository steeringWheelRepository;
    private final TransmissionEntityRepository transmissionRepository;
    private final WheelsEntityRepository wheelsRepository;

    public BasicConfigurationRepositoryAdapter(
            BasicConfigurationEntityRepository repository,
            CarModelEntityRepository carModelRepository,
            EngineEntityRepository engineRepository,
            BodyworkEntityRepository bodyworkRepository,
            InteriorEntityRepository interiorRepository,
            SteeringWheelEntityRepository steeringWheelRepository,
            TransmissionEntityRepository transmissionRepository,
            WheelsEntityRepository wheelsRepository
    ) {
        this.repository = repository;
        this.carModelRepository = carModelRepository;
        this.engineRepository = engineRepository;
        this.bodyworkRepository = bodyworkRepository;
        this.interiorRepository = interiorRepository;
        this.steeringWheelRepository = steeringWheelRepository;
        this.transmissionRepository = transmissionRepository;
        this.wheelsRepository = wheelsRepository;
    }

    @Override
    public List<CarConfiguration> getAll() {
        return repository.findAllByRemovedFalse().stream().map(BasicConfigurationEntity::toDomain).toList();
    }

    @Override
    public List<CarConfiguration> getByFilter(BasicConfigurationFilter filter) {
        return repository.findAll(BasicConfigurationSpecifications.byFilter(filter)).stream()
                .map(BasicConfigurationEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<CarConfiguration> getById(UUID id) {
        return repository.findByIdAndRemovedFalse(id).map(BasicConfigurationEntity::toDomain);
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
        List<BasicConfigurationEntity> entities = repository.findAllByRemovedFalse();
        entities.forEach(entity -> entity.setRemoved(true));
        repository.saveAll(entities);
    }

    @Override
    public CarConfiguration save(CarConfiguration configuration) {

        return repository.save(BasicConfigurationEntity.fromDomain(
                configuration,
                AdapterSupport.resolveModel(configuration.carModel(), carModelRepository),
                AdapterSupport.resolveEngine(configuration.carEquipment().engine(), engineRepository, carModelRepository),
                AdapterSupport.resolveBodywork(configuration.carEquipment().bodywork(), bodyworkRepository, carModelRepository),
                AdapterSupport.resolveInterior(configuration.carEquipment().interior(), interiorRepository, carModelRepository),
                AdapterSupport.resolveSteeringWheel(configuration.carEquipment().steeringWheel(), steeringWheelRepository, carModelRepository),
                AdapterSupport.resolveTransmission(configuration.carEquipment().transmission(), transmissionRepository, carModelRepository),
                AdapterSupport.resolveWheels(configuration.carEquipment().wheels(), wheelsRepository, carModelRepository)
        )).toDomain();
    }
}
