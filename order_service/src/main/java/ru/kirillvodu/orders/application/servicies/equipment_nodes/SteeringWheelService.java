package ru.kirillvodu.orders.application.servicies.equipment_nodes;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.SteeringWheelRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.SteeringWheelCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.SteeringWheelReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.SteeringWheelUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.EquipmentNodeMapper;

import java.util.List;
import java.util.UUID;

@Service
public class SteeringWheelService {
    private final SteeringWheelRepository repository;
    private final EquipmentNodeMapper mapper;

    public SteeringWheelService(SteeringWheelRepository repository, EquipmentNodeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<SteeringWheelReadDTO> getAll() {
        return mapper.steeringWheelListToDto(repository.getAll());
    }

    public SteeringWheelReadDTO getById(UUID id) {
        return repository.getById(id)
                .map(mapper::steeringWheelToDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("SteeringWheel", id));
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public SteeringWheelReadDTO create(SteeringWheelCreateDTO request) {
        return mapper.steeringWheelToDto(repository.save(mapper.dtoToSteeringWheel(request)));
    }

    public SteeringWheelReadDTO save(SteeringWheelUpdateDTO request) {
        return mapper.steeringWheelToDto(repository.save(mapper.dtoToSteeringWheel(request)));
    }
}
