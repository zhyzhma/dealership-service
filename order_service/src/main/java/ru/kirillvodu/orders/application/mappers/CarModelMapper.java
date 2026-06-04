package ru.kirillvodu.orders.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.kirillvodu.orders.application.contracts.DTO.create.CarModelCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarModelReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.CarModelUpdateDTO;
import ru.kirillvodu.orders.domain.car.abstactions.CarModel;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CarModelMapper {
    CarModelReadDTO toDto(CarModel quantity);

    List<CarModelReadDTO> toDtoList(List<CarModel> list);

    @Mapping(target = "id", ignore = true)
    CarModel toDomain(CarModelCreateDTO dto);

    CarModel toDomain(CarModelUpdateDTO dto);
}
