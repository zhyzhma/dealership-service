package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import ru.kirillvodu.orders.application.abstactions.repositories.CarModelRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.*;
import ru.kirillvodu.orders.application.contracts.DTO.read.*;
import ru.kirillvodu.orders.application.contracts.DTO.update.*;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;
import ru.kirillvodu.orders.domain.car.equipment_nodes.*;

import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {CarModelMapper.class, ValueObjectMapper.class, EnumMapper.class}
)
public abstract class EquipmentNodeMapper {
    @Autowired
    protected CarModelRepository carModelRepository;

    public abstract BodyworkReadDTO bodyworkToDto(Bodywork bodywork);
    public abstract EngineReadDTO engineToDto(Engine engine);
    public abstract InteriorReadDTO interiorToDto(Interior interior);
    public abstract SteeringWheelReadDTO steeringWheelToDto(SteeringWheel steeringWheel);
    public abstract TransmissionReadDTO transmissionToDto(Transmission transmission);
    public abstract WheelsReadDTO wheelsToDto(Wheels wheels);

    public abstract List<BodyworkReadDTO> bodyworkListToDto(List<Bodywork> bodyworks);
    public abstract List<EngineReadDTO> engineListToDto(List<Engine> engines);
    public abstract List<InteriorReadDTO> interiorListToDto(List<Interior> interiors);
    public abstract List<SteeringWheelReadDTO> steeringWheelListToDto(List<SteeringWheel> steeringWheels);
    public abstract List<TransmissionReadDTO> transmissionListToDto(List<Transmission> transmissions);
    public abstract List<WheelsReadDTO> wheelsListToDto(List<Wheels> wheels);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Bodywork dtoToBodywork(BodyworkCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Engine dtoToEngine(EngineCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Interior dtoToInterior(InteriorCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract SteeringWheel dtoToSteeringWheel(SteeringWheelCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Transmission dtoToTransmission(TransmissionCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Wheels dtoToWheels(WheelsCreateDTO dto);

    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Bodywork dtoToBodywork(BodyworkUpdateDTO dto);

    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Engine dtoToEngine(EngineUpdateDTO dto);

    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Interior dtoToInterior(InteriorUpdateDTO dto);

    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract SteeringWheel dtoToSteeringWheel(SteeringWheelUpdateDTO dto);

    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Transmission dtoToTransmission(TransmissionUpdateDTO dto);

    @Mapping(target = "compatibleModels", qualifiedByName = "toCarModelsFromId")
    public abstract Wheels dtoToWheels(WheelsUpdateDTO dto);

    @Named("toCarModelsFromId")
    protected List<CarModel> toCarModelsFromId(List<UUID> compatibleModels) {
        return compatibleModels.stream()
                .map(id -> carModelRepository.getById(id)
                        .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car model", id)))
                .toList();
    }
}
