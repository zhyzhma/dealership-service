package ru.kirillvodu.storage.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.storage.application.abstactions.repositories.AvailableEquipmentNodeRepository;
import ru.kirillvodu.storage.application.contracts.DTO.create.EquipmentNodeQuantityCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.EquipmentNodeQuantityReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.EquipmentNodeQuantityUpdateDTO;
import ru.kirillvodu.storage.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.storage.application.mappers.AvailableEquipmentNodeMapper;

import java.util.List;
import java.util.UUID;

@Service
public class AvailableEquipmentNodeService {
    private final AvailableEquipmentNodeRepository repository;
    private final AvailableEquipmentNodeMapper mapper;

    public AvailableEquipmentNodeService(AvailableEquipmentNodeRepository repository,
                                         AvailableEquipmentNodeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<EquipmentNodeQuantityReadDTO> getAll() {
        return mapper.toDtoList(repository.getAll());
    }

    public EquipmentNodeQuantityReadDTO getById(UUID id) {
        return repository.getById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("EquipmentNodeQuantity", id));
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public EquipmentNodeQuantityReadDTO create(EquipmentNodeQuantityCreateDTO request) {
        return mapper.toDto(repository.save(mapper.toDomain(request)));
    }

    public EquipmentNodeQuantityReadDTO save(EquipmentNodeQuantityUpdateDTO request) {
        return mapper.toDto(repository.save(mapper.toDomain(request)));
    }
}
