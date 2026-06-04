package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.kirillvodu.orders.application.contracts.DTO.create.DealershipManagerCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.DealershipManagerReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.DealershipManagerUpdateDTO;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DealershipManagerMapper {
    DealershipManagerReadDTO toDto(DealershipManager quantity);

    List<DealershipManagerReadDTO> toDtoList(List<DealershipManager> list);

    @Mapping(target = "id", ignore = true)
    DealershipManager toDomain(DealershipManagerCreateDTO dto);

    DealershipManager toDomain(DealershipManagerUpdateDTO dto);
}
