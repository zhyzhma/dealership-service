package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import ru.kirillvodu.orders.application.abstactions.repositories.CarModelRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.*;
import ru.kirillvodu.orders.application.contracts.DTO.create.CarConfigurationCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarConfigurationReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.CarConfigurationUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.car.abstactions.CarConfiguration;
import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.enums.Color;
import ru.kirillvodu.orders.domain.value_objects.Money;
import ru.kirillvodu.orders.domain.car.equipment_nodes.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {EquipmentNodeMapper.class, ValueObjectMapper.class, CarModelMapper.class, EnumMapper.class}
)
public abstract class CarConfigurationMapper {
    @Autowired

    protected EngineRepository engineRepository;
    @Autowired
    protected BodyworkRepository bodyworkRepository;
    @Autowired
    protected InteriorRepository interiorRepository;
    @Autowired
    protected SteeringWheelRepository steeringWheelRepository;
    @Autowired
    protected TransmissionRepository transmissionRepository;
    @Autowired
    protected WheelsRepository wheelsRepository;
    @Autowired
    protected CarModelRepository carModelRepository;

    @Mapping(target = "engine", source = "carEquipment.engine")
    @Mapping(target = "bodywork", source = "carEquipment.bodywork")
    @Mapping(target = "interior", source = "carEquipment.interior")
    @Mapping(target = "transmission", source = "carEquipment.transmission")
    @Mapping(target = "steeringWheel", source = "carEquipment.steeringWheel")
    @Mapping(target = "wheels", source = "carEquipment.wheels")
    public abstract CarConfigurationReadDTO toDto(CarConfiguration configuration);

    public abstract List<CarConfigurationReadDTO> toDtoList(List<CarConfiguration> configurations);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carModel", source = "carModelId", qualifiedByName = "carModelFromId")
    @Mapping(target = "basePrice", source = "basePrice", qualifiedByName = "moneyFromBigDecimal")
    @Mapping(target = "color", source = "color", qualifiedByName = "colorFromString")
    @Mapping(target = "carEquipment", source = ".", qualifiedByName = "equipmentFromCreateDto")
    public abstract CarConfiguration toDomain(CarConfigurationCreateDTO dto);

    @Mapping(target = "carModel", source = "carModelId", qualifiedByName = "carModelFromId")
    @Mapping(target = "basePrice", source = "basePrice", qualifiedByName = "moneyFromBigDecimal")
    @Mapping(target = "color", source = "color", qualifiedByName = "colorFromString")
    @Mapping(target = "carEquipment", source = ".", qualifiedByName = "equipmentFromUpdateDto")
    public abstract CarConfiguration toDomain(CarConfigurationUpdateDTO dto);

    @Named("equipmentFromCreateDto")
    protected CarEquipment equipmentFromCreateDto(CarConfigurationCreateDTO dto) {
        return new CarEquipment(
                engineFromId(dto.engineId()),
                bodyworkFromId(dto.bodyworkId()),
                interiorFromId(dto.interiorId()),
                steeringWheelFromId(dto.steeringWheelId()),
                transmissionFromId(dto.transmissionId()),
                wheelsFromId(dto.wheelsId())
        );
    }

    @Named("equipmentFromUpdateDto")
    protected CarEquipment equipmentFromUpdateDto(CarConfigurationUpdateDTO dto) {
        return new CarEquipment(
                engineFromId(dto.engineId()),
                bodyworkFromId(dto.bodyworkId()),
                interiorFromId(dto.interiorId()),
                steeringWheelFromId(dto.steeringWheelId()),
                transmissionFromId(dto.transmissionId()),
                wheelsFromId(dto.wheelsId())
        );
    }

    @Named("carModelFromId")
    protected CarModel carModelFromId(UUID id) {
        return carModelRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("Car model", id));
    }

    @Named("moneyFromBigDecimal")
    protected Money moneyFromBigDecimal(BigDecimal value) {
        return new Money(value);
    }

    @Named("colorFromString")
    protected Color colorFromString(String value) {
        return Color.fromString(value);
    }

    @Named("engineFromId")
    protected Engine engineFromId(UUID id) {
        return engineRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("Engine", id));
    }

    @Named("bodyworkFromId")
    protected Bodywork bodyworkFromId(UUID id) {
        return bodyworkRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("Bodywork", id));
    }

    @Named("interiorFromId")
    protected Interior interiorFromId(UUID id) {
        return interiorRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("Interior", id));
    }

    @Named("steeringWheelFromId")
    protected SteeringWheel steeringWheelFromId(UUID id) {
        return steeringWheelRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("SteeringWheel", id));
    }

    @Named("transmissionFromId")
    protected Transmission transmissionFromId(UUID id) {
        return transmissionRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("Transmission", id));
    }

    @Named("wheelsFromId")
    protected Wheels wheelsFromId(UUID id) {
        return wheelsRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("Wheels", id));
    }
}
