package ru.kirillvodu.storage.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.kirillvodu.storage.application.contracts.DTO.read.AssemblyOrderReadDTO;
import ru.kirillvodu.storage.domain.orders.AssemblyOrder;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AssemblyOrderMapper {
    AssemblyOrderReadDTO toDto(AssemblyOrder order);

    List<AssemblyOrderReadDTO> toDtoList(List<AssemblyOrder> list);
}
