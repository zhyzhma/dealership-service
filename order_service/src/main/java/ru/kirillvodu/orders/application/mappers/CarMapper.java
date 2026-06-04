package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import ru.kirillvodu.orders.application.abstactions.repositories.CarModelRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.*;
import ru.kirillvodu.orders.application.contracts.DTO.create.CarCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarEquipmentReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.CarUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.car.abstactions.CarEquipment;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.*;

import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {CarModelMapper.class, EquipmentNodeMapper.class, ValueObjectMapper.class, EnumMapper.class}
)
public abstract class CarMapper {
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

    @Mapping(target = "totalPrice", expression = "java(car.totalPrice().getValue())")
    @Mapping(target = "basePrice", expression = "java(car.basePrice().getValue())")
    public abstract CarReadDTO toDto(Car car);
    public abstract List<CarReadDTO> toDtoList(List<Car> cars);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "equipment", source = ".", qualifiedByName = "equipmentFromCreateDto")
    @Mapping(target = "model", source = "model", qualifiedByName = "modelFromId")
    @Mapping(target = "basePrice", expression = "java(new Money(dto.price()))")
    public abstract Car toCar(CarCreateDTO dto);

    @Mapping(target = "equipment", source = ".", qualifiedByName = "equipmentFromUpdateDto")
    @Mapping(target = "model", source = "model", qualifiedByName = "modelFromId")
    @Mapping(target = "basePrice", expression = "java(new Money(dto.price()))")
    public abstract Car toCar(CarUpdateDTO dto);

    public abstract CarEquipmentReadDTO equipmentToDto(CarEquipment equipment);

    @Named("modelFromId")
    protected CarModel modelFromId(UUID id) {
        return carModelRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("CarModel", id));
    }

    @Named("equipmentFromCreateDto")
    protected CarEquipment equipmentFromCreateDto(CarCreateDTO dto) {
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
    protected CarEquipment equipmentFromUpdateDto(CarUpdateDTO dto) {
        return new CarEquipment(
                engineFromId(dto.engineId()),
                bodyworkFromId(dto.bodyworkId()),
                interiorFromId(dto.interiorId()),
                steeringWheelFromId(dto.steeringWheelId()),
                transmissionFromId(dto.transmissionId()),
                wheelsFromId(dto.wheelsId())
        );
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
