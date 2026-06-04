package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.ClientRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.DealershipManagerRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.AvailableCarOrderCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.AvailableCarOrderReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.AvailableCarOrderUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.domain.car.Car;
import ru.kirillvodu.orders.domain.orders.available_car.AvailableCarOrder;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
uses = { CarMapper.class, ClientMapper.class, DealershipManagerMapper.class})
public abstract class AvailableCarOrderMapper {
    @Autowired
    protected AvailableCarRepository carRepository;
    @Autowired
    protected DealershipManagerRepository dealershipManagerRepository;
    @Autowired
    protected ClientRepository clientRepository;

    @Mapping(target = "state", expression = "java(order.getStateValue().name())")
    public abstract AvailableCarOrderReadDTO toDto(AvailableCarOrder order);
    public abstract List<AvailableCarOrderReadDTO> toDtoList(List<AvailableCarOrder> order);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "car", source = "carId", qualifiedByName = "carFromId")
    @Mapping(target = "client", source = "clientId", qualifiedByName = "clientFromId")
    @Mapping(target = "manager", source = "managerId", qualifiedByName = "dealershipManagerFromId")
    public abstract AvailableCarOrder toDomain(AvailableCarOrderCreateDTO dto);

    @Mapping(target = "car", source = "carId", qualifiedByName = "carFromId")
    @Mapping(target = "client", source = "clientId", qualifiedByName = "clientFromId")
    @Mapping(target = "manager", source = "managerId", qualifiedByName = "dealershipManagerFromId")
    public abstract AvailableCarOrder toDomain(AvailableCarOrderUpdateDTO dto);

    @Named("carFromId")
    protected Car carFromId(UUID id) {
        return carRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car", id));
    }

    @Named("clientFromId")
    protected Client clientFromId(UUID id) {
        return clientRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Client", id));
    }

    @Named("dealershipManagerFromId")
    protected DealershipManager dealershipManagerFromId(UUID id) {
        return dealershipManagerRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("DealershipManager", id));
    }
}
