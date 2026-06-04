package ru.kirillvodu.orders.application.servicies.equipment_nodes;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.EngineRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.EngineCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.EngineReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.EngineUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.EquipmentNodeMapper;

import java.util.List;
import java.util.UUID;

@Service
public class EngineService {
    private final EngineRepository repository;
    private final EquipmentNodeMapper mapper;

    public EngineService(EngineRepository repository, EquipmentNodeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<EngineReadDTO> getAll() {
        return mapper.engineListToDto(repository.getAll());
    }

    public EngineReadDTO getById(UUID id) {
        return repository.getById(id)
                .map(mapper::engineToDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Engine", id));
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public EngineReadDTO create(EngineCreateDTO request) {
        return mapper.engineToDto(repository.save(mapper.dtoToEngine(request)));
    }

    public EngineReadDTO save(EngineUpdateDTO request) {
        return mapper.engineToDto(repository.save(mapper.dtoToEngine(request)));
    }
}
