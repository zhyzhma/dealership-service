package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.BasicConfigurationRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.CarConfigurationCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.CarConfigurationReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.CarConfigurationUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.filters.BasicConfigurationFilter;
import ru.kirillvodu.orders.application.mappers.CarConfigurationMapper;

import java.util.List;
import java.util.UUID;

@Service
public class BasicConfigurationService {
    private final BasicConfigurationRepository repository;
    private final CarConfigurationMapper mapper;

    public BasicConfigurationService(BasicConfigurationRepository repository,
                                     CarConfigurationMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<CarConfigurationReadDTO> getAll() {
        return mapper.toDtoList(repository.getAll());
    }

    public List<CarConfigurationReadDTO> getByFilter(BasicConfigurationFilter filter) {
        return mapper.toDtoList(repository.getByFilter(filter));
    }

    public CarConfigurationReadDTO getById(UUID id) {
        return repository.getById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Car basic configuration", id));
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public CarConfigurationReadDTO create(CarConfigurationCreateDTO request) {
        return mapper.toDto(repository.save(mapper.toDomain(request)));
    }

    public CarConfigurationReadDTO save(CarConfigurationUpdateDTO request) {
        return mapper.toDto(repository.save(mapper.toDomain(request)));
    }
}
