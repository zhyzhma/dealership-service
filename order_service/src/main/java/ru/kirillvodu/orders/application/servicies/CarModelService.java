package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.CarModelRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.CarModelCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarModelReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.CarModelUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.CarModelMapper;

import java.util.List;
import java.util.UUID;

@Service
public class CarModelService {
    private final CarModelRepository carModelRepository;
    private final CarModelMapper carModelMapper;

    public CarModelService(CarModelRepository carModelRepository, CarModelMapper carModelMapper) {
        this.carModelRepository = carModelRepository;
        this.carModelMapper = carModelMapper;
    }

    public List<CarModelReadDTO> getAll() {
        return carModelMapper.toDtoList(carModelRepository.getAll());
    }

    public CarModelReadDTO getById(UUID id) {
        return carModelRepository.getById(id)
                .map(carModelMapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car model", id));
    }

    public void deleteById(UUID id) {
        carModelRepository.deleteById(id);
    }

    public void deleteAll() {
        carModelRepository.deleteAll();
    }

    public CarModelReadDTO save(CarModelUpdateDTO request) {
        return carModelMapper.toDto(carModelRepository.save(carModelMapper.toDomain(request)));
    }

    public CarModelReadDTO create(CarModelCreateDTO request) {
        return carModelMapper.toDto(carModelRepository.save(carModelMapper.toDomain(request)));
    }
}
