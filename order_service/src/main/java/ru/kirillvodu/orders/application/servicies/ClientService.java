package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.ClientRepository;
import ru.kirillvodu.orders.application.abstactions.security.IdentityProvider;
import ru.kirillvodu.orders.application.contracts.DTO.create.ClientCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.ClientReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.ClientUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.ClientMapper;

import java.util.List;
import java.util.UUID;

@Service
public class ClientService {
    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final IdentityProvider identityProvider;
    
    public ClientService(ClientRepository clientRepository,
                         ClientMapper clientMapper,
                         IdentityProvider identityProvider) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.identityProvider = identityProvider;
    }

    public List<ClientReadDTO> getAll() {
        return clientMapper.toDtoList(clientRepository.getAll());
    }

    public ClientReadDTO getById(UUID id) {
        return clientRepository.getById(id)
                .map(clientMapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("Client", id));
    }

    public void deleteById(UUID id) {
        clientRepository.deleteById(id);
    }

    public void deleteAll() {
        clientRepository.deleteAll();
    }

    public ClientReadDTO update(ClientUpdateDTO request) {
        return clientMapper.toDto(clientRepository.update(clientMapper.toDomain(request)));
    }

    public ClientReadDTO create(ClientCreateDTO request) {
        identityProvider.addRole(request.authId().toString(), "CLIENT");

        return clientMapper.toDto(clientRepository
                .persist(clientMapper.toDomain(request), request.authId()));
    }
}
