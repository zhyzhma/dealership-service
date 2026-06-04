package ru.kirillvodu.orders.application.servicies.equipment_nodes;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.BodyworkRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.BodyworkCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.BodyworkReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.BodyworkUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.EquipmentNodeMapper;

import java.util.List;
import java.util.UUID;

@Service
public class BodyworkService {
    private final BodyworkRepository repository;
    private final EquipmentNodeMapper mapper;

    public BodyworkService(BodyworkRepository repository, EquipmentNodeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<BodyworkReadDTO> getAll() {
        return mapper.bodyworkListToDto(repository.getAll());
    }

    public BodyworkReadDTO getById(UUID id) {
        return repository.getById(id)
                .map(mapper::bodyworkToDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Bodywork", id));
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public BodyworkReadDTO create(BodyworkCreateDTO request) {
        return mapper.bodyworkToDto(repository.save(mapper.dtoToBodywork(request)));
    }

    public BodyworkReadDTO save(BodyworkUpdateDTO request) {
        return mapper.bodyworkToDto(repository.save(mapper.dtoToBodywork(request)));
    }
}
