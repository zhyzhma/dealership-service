package ru.kirillvodu.orders.application.servicies.equipment_nodes;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.InteriorRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.InteriorCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.InteriorReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.InteriorUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.EquipmentNodeMapper;

import java.util.List;
import java.util.UUID;

@Service
public class InteriorService {
    private final InteriorRepository repository;
    private final EquipmentNodeMapper mapper;

    public InteriorService(InteriorRepository repository, EquipmentNodeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<InteriorReadDTO> getAll() {
        return mapper.interiorListToDto(repository.getAll());
    }

    public InteriorReadDTO getById(UUID id) {
        return repository.getById(id)
                .map(mapper::interiorToDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Interior", id));
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public InteriorReadDTO create(InteriorCreateDTO request) {
        return mapper.interiorToDto(repository.save(mapper.dtoToInterior(request)));
    }

    public InteriorReadDTO save(InteriorUpdateDTO request) {
        return mapper.interiorToDto(repository.save(mapper.dtoToInterior(request)));
    }
}
