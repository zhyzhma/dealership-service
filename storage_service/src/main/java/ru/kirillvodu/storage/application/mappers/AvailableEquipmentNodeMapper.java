package ru.kirillvodu.storage.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.kirillvodu.storage.application.contracts.DTO.create.EquipmentNodeQuantityCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.EquipmentNodeQuantityReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.EquipmentNodeQuantityUpdateDTO;
import ru.kirillvodu.storage.domain.EquipmentNodeQuantity;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AvailableEquipmentNodeMapper {
    EquipmentNodeQuantityReadDTO toDto(EquipmentNodeQuantity quantity);

    List<EquipmentNodeQuantityReadDTO> toDtoList(List<EquipmentNodeQuantity> list);

    @Mapping(target = "id", ignore = true)
    EquipmentNodeQuantity toDomain(EquipmentNodeQuantityCreateDTO dto);

    EquipmentNodeQuantity toDomain(EquipmentNodeQuantityUpdateDTO dto);
}
