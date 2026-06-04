package ru.kirillvodu.storage.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.kirillvodu.storage.application.contracts.DTO.create.StorageAdminCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.StorageAdminReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.StorageAdminUpdateDTO;
import ru.kirillvodu.storage.domain.StorageAdmin;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface StorageAdminMapper {
    StorageAdminReadDTO toDto(StorageAdmin quantity);

    List<StorageAdminReadDTO> toDtoList(List<StorageAdmin> list);

    @Mapping(target = "id", ignore = true)
    StorageAdmin toDomain(StorageAdminCreateDTO dto);

    StorageAdmin toDomain(StorageAdminUpdateDTO dto);
}