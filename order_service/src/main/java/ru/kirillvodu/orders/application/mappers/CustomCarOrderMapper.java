package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.springframework.beans.factory.annotation.Autowired;
import ru.kirillvodu.orders.application.abstactions.repositories.CarModelRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.ClientRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.DealershipManagerRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.*;
import ru.kirillvodu.orders.application.contracts.DTO.create.CustomCarOrderCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CustomCarOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.CustomCarOrderUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.car.CarBuilder;
import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.car.equipment_nodes.*;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrder;
import ru.kirillvodu.orders.domain.orders.custom_car.CustomCarOrderStateValue;
import ru.kirillvodu.orders.domain.orders.custom_car.custom_car_order_states.CustomCarOrderState;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.users.DealershipManager;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {ClientMapper.class, CarMapper.class, DealershipManagerMapper.class}
)
public abstract class CustomCarOrderMapper {

    @Autowired ClientRepository clientRepository;
    @Autowired DealershipManagerRepository dealershipManagerRepository;
    @Autowired CarModelRepository carModelRepository;
    @Autowired EngineRepository engineRepository;
    @Autowired BodyworkRepository bodyworkRepository;
    @Autowired InteriorRepository interiorRepository;
    @Autowired SteeringWheelRepository steeringWheelRepository;
    @Autowired TransmissionRepository transmissionRepository;
    @Autowired WheelsRepository wheelsRepository;

    @Mapping(target = "state", expression = "java(customCarOrder.getStateValue().name())")
    public abstract CustomCarOrderReadDTO toDto(CustomCarOrder customCarOrder);

    public abstract List<CustomCarOrderReadDTO> toDtoList(List<CustomCarOrder> customCarOrders);

    public CustomCarOrder toDomain(CustomCarOrderCreateDTO dto) {
        Client client = clientRepository.getById(dto.clientId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Client", dto.clientId()));
        DealershipManager manager = dealershipManagerRepository.getById(dto.managerId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("DealershipManager", dto.managerId()));
        Car car = buildCar(dto.carModelId(), dto.color(), dto.basePrice(), dto.engineId(),
                dto.bodyworkId(), dto.interiorId(), dto.steeringWheelId(),
                dto.transmissionId(), dto.wheelsId());
        return new CustomCarOrder(client, car, manager);
    }

    public CustomCarOrder toDomain(CustomCarOrderUpdateDTO dto) {
        Client client = clientRepository.getById(dto.clientId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Client", dto.clientId()));
        DealershipManager manager = dealershipManagerRepository.getById(dto.managerId())
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("DealershipManager", dto.managerId()));
        Car car = buildCar(dto.carModelId(), dto.color(), dto.basePrice(), dto.engineId(),
                dto.bodyworkId(), dto.interiorId(), dto.steeringWheelId(),
                dto.transmissionId(), dto.wheelsId());
        return CustomCarOrder.reconstruct(dto.id(), client, car, manager,
                CustomCarOrderState.from(CustomCarOrderStateValue.PLACED));
    }

    private Car buildCar(UUID carModelId, Color color, java.math.BigDecimal basePrice,
                         UUID engineId, UUID bodyworkId, UUID interiorId,
                         UUID steeringWheelId, UUID transmissionId, UUID wheelsId) {
        CarModel model = carModelRepository.getById(carModelId)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("CarModel", carModelId));
        Engine engine = engineRepository.getById(engineId)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Engine", engineId));
        Bodywork bodywork = bodyworkRepository.getById(bodyworkId)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Bodywork", bodyworkId));
        Interior interior = interiorRepository.getById(interiorId)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Interior", interiorId));
        SteeringWheel steeringWheel = steeringWheelRepository.getById(steeringWheelId)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("SteeringWheel", steeringWheelId));
        Transmission transmission = transmissionRepository.getById(transmissionId)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Transmission", transmissionId));
        Wheels wheels = wheelsRepository.getById(wheelsId)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Wheels", wheelsId));

        return new CarBuilder()
                .withConfiguration(new ru.kirillvodu.orders.domain.car.abstactions.CarConfiguration(
                        null, model, new Money(basePrice), color,
                        new CarEquipment(engine, bodywork, interior, steeringWheel, transmission, wheels)))
                .build();
    }
}
