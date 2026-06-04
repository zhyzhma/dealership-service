package ru.kirillvodu.orders.application.servicies.equipment_nodes;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.WheelsRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.WheelsCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.WheelsReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.WheelsUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.EquipmentNodeMapper;

import java.util.List;
import java.util.UUID;

@Service
public class WheelsService {
    private final WheelsRepository repository;
    private final EquipmentNodeMapper mapper;

    public WheelsService(WheelsRepository repository, EquipmentNodeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<WheelsReadDTO> getAll() {
        return mapper.wheelsListToDto(repository.getAll());
    }

    public WheelsReadDTO getById(UUID id) {
        return repository.getById(id)
                .map(mapper::wheelsToDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Wheels", id));
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public WheelsReadDTO create(WheelsCreateDTO request) {
        return mapper.wheelsToDto(repository.save(mapper.dtoToWheels(request)));
    }

    public WheelsReadDTO save(WheelsUpdateDTO request) {
        return mapper.wheelsToDto(repository.save(mapper.dtoToWheels(request)));
    }
}
