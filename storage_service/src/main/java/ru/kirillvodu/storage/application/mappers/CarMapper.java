package ru.kirillvodu.storage.application.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.kirillvodu.storage.application.contracts.DTO.create.CarCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.CarUpdateDTO;
import ru.kirillvodu.storage.domain.Car;

import java.util.List;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {ValueObjectMapper.class, EnumMapper.class}
)
public interface CarMapper {
    CarReadDTO toDto(Car car);

    List<CarReadDTO> toDtoList(List<Car> cars);

    @Mapping(target = "reserved", constant = "false")
    Car toCar(CarCreateDTO dto);

    Car toCar(CarUpdateDTO dto);
}
