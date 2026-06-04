package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.ClientRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.TestDriveOrderCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.TestDriveOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.TestDriveOrderUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.TestDriveOrder;
import ru.kirillvodu.orders.domain.users.Client;

import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {ClientMapper.class, CarMapper.class}
)
public abstract class TestDriveOrderMapper {
    @Autowired
    AvailableCarRepository carRepository;
    @Autowired
    ClientRepository clientRepository;

    public abstract TestDriveOrderReadDTO toDto(TestDriveOrder customCarOrder);

    public abstract List<TestDriveOrderReadDTO> toDtoList(List<TestDriveOrder> customCarOrders);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "car", source = "carId", qualifiedByName = "carFromId")
    @Mapping(target = "client", source = "clientId", qualifiedByName = "clientFromId")
    public abstract TestDriveOrder toDomain(TestDriveOrderCreateDTO dto);

    @Mapping(target = "car", source = "carId", qualifiedByName = "carFromId")
    @Mapping(target = "client", source = "clientId", qualifiedByName = "clientFromId")
    public abstract TestDriveOrder toDomain(TestDriveOrderUpdateDTO dto);

    @Named("carFromId")
    protected Car carFromId(UUID id) {
        return carRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("Car", id));
    }

    @Named("clientFromId")
    protected Client clientFromId(UUID id) {
        return clientRepository.getById(id).orElseThrow(() -> ObjectNotFoundException.idNotExist("Client", id));
    }
}
