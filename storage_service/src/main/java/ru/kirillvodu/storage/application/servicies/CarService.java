package ru.kirillvodu.storage.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.storage.application.abstactions.repositories.AvailableCarRepository;
import ru.kirillvodu.storage.application.contracts.DTO.create.CarCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.CarReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.CarUpdateDTO;
import ru.kirillvodu.storage.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.storage.application.mappers.CarMapper;
import ru.kirillvodu.storage.domain.Car;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class CarService {
    private final AvailableCarRepository carRepository;
    private final CarMapper carMapper;

    public CarService(AvailableCarRepository carRepository,
                      CarMapper carMapper) {
        this.carRepository = carRepository;
        this.carMapper = carMapper;
    }

    public List<CarReadDTO> getAll() {
        return carMapper.toDtoList(carRepository.getAll());
    }

    public List<CarReadDTO> getByIds(Set<UUID> ids) {
        return carMapper.toDtoList(carRepository.getByIds(ids));
    }

    public CarReadDTO getById(UUID id) {
        return carRepository.getById(id)
                .map(carMapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car", id));
    }

    public void deleteById(UUID id) {
        carRepository.deleteById(id);
    }

    public void deleteAll() {
        carRepository.deleteAll();
    }

    public CarReadDTO save(CarUpdateDTO request) {
        Car car = carMapper.toCar(request);
        Car newCar = carRepository.save(car);
        return carMapper.toDto(newCar);
    }

    public CarReadDTO create(CarCreateDTO request) {
        return carMapper.toDto(carRepository.save(carMapper.toCar(request)));
    }
}
