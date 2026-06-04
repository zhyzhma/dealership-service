package ru.kirillvodu.orders.infrastructure.persistence.adapters;

import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.*;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.users.DealershipManager;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.infrastructure.persistence.entities.*;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.*;

import java.util.List;

final class AdapterSupport {
    private AdapterSupport() {
    }

    static void markRemoved(BaseEntity entity) {
        entity.setRemoved(true);
    }

    static List<CarModelEntity> resolveModels(List<CarModel> models, CarModelEntityRepository repository) {
        return models.stream()
                .map(model -> resolveModel(model, repository))
                .toList();
    }

    static CarModelEntity resolveModel(CarModel model, CarModelEntityRepository repository) {
        return repository.save(CarModelEntity.fromDomain(model));
    }

    static EngineEntity resolveEngine(Engine engine, EngineEntityRepository engineRepository, CarModelEntityRepository modelRepository) {
        return engineRepository.save(EngineEntity.fromDomain(engine, resolveModels(engine.compatibleModels(), modelRepository)));
    }

    static BodyworkEntity resolveBodywork(Bodywork bodywork, BodyworkEntityRepository bodyworkRepository, CarModelEntityRepository modelRepository) {
        return bodyworkRepository.save(BodyworkEntity.fromDomain(bodywork, resolveModels(bodywork.compatibleModels(), modelRepository)));
    }

    static InteriorEntity resolveInterior(Interior interior, InteriorEntityRepository interiorRepository, CarModelEntityRepository modelRepository) {
        return interiorRepository.save(InteriorEntity.fromDomain(interior, resolveModels(interior.compatibleModels(), modelRepository)));
    }

    static SteeringWheelEntity resolveSteeringWheel(SteeringWheel steeringWheel, SteeringWheelEntityRepository repository, CarModelEntityRepository modelRepository) {
        return repository.save(SteeringWheelEntity.fromDomain(steeringWheel, resolveModels(steeringWheel.compatibleModels(), modelRepository)));
    }

    static TransmissionEntity resolveTransmission(Transmission transmission, TransmissionEntityRepository repository, CarModelEntityRepository modelRepository) {
        return repository.save(TransmissionEntity.fromDomain(transmission, resolveModels(transmission.compatibleModels(), modelRepository)));
    }

    static WheelsEntity resolveWheels(Wheels wheels, WheelsEntityRepository repository, CarModelEntityRepository modelRepository) {
        return repository.save(WheelsEntity.fromDomain(wheels, resolveModels(wheels.compatibleModels(), modelRepository)));
    }

    static ClientEntity resolveClient(Client client, ClientEntityRepository repository) {
        ClientEntity clientEntity = repository.findById(client.id())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Client", client.id()));
        return repository.save(ClientEntity.fromDomain(client, clientEntity.getKeycloakId()));
    }

    static DealershipManagerEntity resolveManager(DealershipManager manager, DealershipManagerEntityRepository repository) {
        DealershipManagerEntity managerEntity = repository.findById(manager.id())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("DealershipManager", manager.id()));
        return repository.save(DealershipManagerEntity.fromDomain(manager, managerEntity.getKeycloakId()));
    }

}
