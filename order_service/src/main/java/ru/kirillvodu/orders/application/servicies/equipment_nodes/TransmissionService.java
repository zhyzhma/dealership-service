package ru.kirillvodu.orders.application.servicies.equipment_nodes;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.equimpent_nodes.TransmissionRepository;
import ru.kirillvodu.orders.application.contracts.DTO.create.TransmissionCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.TransmissionReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.TransmissionUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.EquipmentNodeMapper;

import java.util.List;
import java.util.UUID;

@Service
public class TransmissionService {
    private final TransmissionRepository repository;
    private final EquipmentNodeMapper mapper;

    public TransmissionService(TransmissionRepository repository, EquipmentNodeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<TransmissionReadDTO> getAll() {
        return mapper.transmissionListToDto(repository.getAll());
    }

    public TransmissionReadDTO getById(UUID id) {
        return repository.getById(id)
                .map(mapper::transmissionToDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Transmission", id));
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public TransmissionReadDTO create(TransmissionCreateDTO request) {
        return mapper.transmissionToDto(repository.save(mapper.dtoToTransmission(request)));
    }

    public TransmissionReadDTO save(TransmissionUpdateDTO request) {
        return mapper.transmissionToDto(repository.save(mapper.dtoToTransmission(request)));
    }
}
