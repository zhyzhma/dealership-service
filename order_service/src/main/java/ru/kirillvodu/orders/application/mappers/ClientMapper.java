package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.kirillvodu.orders.application.contracts.DTO.create.ClientCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.ClientReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.ClientUpdateDTO;
import ru.kirillvodu.orders.domain.users.Client;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        uses = ValueObjectMapper.class)
public interface ClientMapper {
    @Mapping(target = "balance", source = "account.balance")
    ClientReadDTO toDto(Client client);

    List<ClientReadDTO> toDtoList(List<Client> clients);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", expression = "java(new Account(new Money(dto.balance())))")
    Client toDomain(ClientCreateDTO dto);

    @Mapping(target = "account", expression = "java(new Account(new Money(dto.balance())))")
    Client toDomain(ClientUpdateDTO dto);
}
