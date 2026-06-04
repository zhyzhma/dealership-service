package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.SystemAdminRepository;
import ru.kirillvodu.orders.application.abstactions.security.IdentityProvider;
import ru.kirillvodu.orders.application.contracts.DTO.create.SystemAdminCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.SystemAdminReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.SystemAdminUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.SystemAdminMapper;
import ru.kirillvodu.orders.domain.users.SystemAdmin;

import java.util.List;
import java.util.UUID;

@Service
public class SystemAdminService {
    private final SystemAdminRepository systemAdminRepository;
    private final SystemAdminMapper systemAdminMapper;
    private final IdentityProvider identityProvider;

    public SystemAdminService(SystemAdminRepository systemAdminRepository,
                              SystemAdminMapper systemAdminMapper,
                              IdentityProvider identityProvider) {
        this.systemAdminRepository = systemAdminRepository;
        this.systemAdminMapper = systemAdminMapper;
        this.identityProvider = identityProvider;
    }

    public List<SystemAdminReadDTO> getAll() {
        return systemAdminMapper.toDtoList(systemAdminRepository.getAll());
    }

    public SystemAdminReadDTO getById(UUID id) {
        return systemAdminRepository.getById(id)
                .map(systemAdminMapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("SystemAdmin", id));
    }

    public void deleteById(UUID id) {
        systemAdminRepository.deleteById(id);
    }

    public void deleteAll() {
        systemAdminRepository.deleteAll();
    }

    public SystemAdminReadDTO update(SystemAdminUpdateDTO request) {
        SystemAdmin saved = systemAdminRepository.update(systemAdminMapper.toDomain(request));
        return systemAdminMapper.toDto(saved);
    }

    public SystemAdminReadDTO create(SystemAdminCreateDTO request) {
        identityProvider.addRole(request.authId().toString(), "SYSTEM_ADMIN");

        return systemAdminMapper.toDto(systemAdminRepository
                .persist(systemAdminMapper.toDomain(request), request.authId()));
    }
}