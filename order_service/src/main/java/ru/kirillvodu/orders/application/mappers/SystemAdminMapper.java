package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.kirillvodu.orders.application.contracts.DTO.create.SystemAdminCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.SystemAdminReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.SystemAdminUpdateDTO;
import ru.kirillvodu.orders.domain.users.SystemAdmin;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SystemAdminMapper {
    SystemAdminReadDTO toDto(SystemAdmin quantity);

    List<SystemAdminReadDTO> toDtoList(List<SystemAdmin> list);

    @Mapping(target = "id", ignore = true)
    SystemAdmin toDomain(SystemAdminCreateDTO dto);

    SystemAdmin toDomain(SystemAdminUpdateDTO dto);
}