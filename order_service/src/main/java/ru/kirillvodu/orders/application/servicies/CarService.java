package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.CarModelRepository;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.filters.CarFilter;
import ru.kirillvodu.orders.application.mappers.CarMapper;

import java.util.List;
import java.util.UUID;

@Service
public class CarService {
    private final AvailableCarRepository carRepository;
    private final CarMapper carMapper;

    public CarService(AvailableCarRepository carRepository,
                      CarMapper carMapper,
                      CarModelRepository carModelRepository) {
        this.carRepository = carRepository;
        this.carMapper = carMapper;
    }

    public List<CarReadDTO> getAll() {
        return carMapper.toDtoList(carRepository.getAll());
    }

    public List<CarReadDTO> getByFilter(CarFilter filter) {
        return carMapper.toDtoList(carRepository.getByFilter(filter));
    }

    public CarReadDTO getById(UUID id) {
        return carRepository.getById(id)
                .map(carMapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car", id));
    }
}
