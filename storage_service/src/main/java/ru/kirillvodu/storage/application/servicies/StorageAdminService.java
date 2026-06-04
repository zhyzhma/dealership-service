package ru.kirillvodu.storage.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.storage.application.abstactions.repositories.StorageAdminRepository;
import ru.kirillvodu.storage.application.abstactions.security.IdentityProvider;
import ru.kirillvodu.storage.application.contracts.DTO.create.StorageAdminCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.StorageAdminReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.StorageAdminUpdateDTO;
import ru.kirillvodu.storage.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.storage.application.mappers.StorageAdminMapper;
import ru.kirillvodu.storage.domain.StorageAdmin;

import java.util.List;
import java.util.UUID;

@Service
public class StorageAdminService {
    private final StorageAdminRepository storageAdminRepository;
    private final StorageAdminMapper storageAdminMapper;
    private final IdentityProvider identityProvider;

    public StorageAdminService(StorageAdminRepository storageAdminRepository,
                               StorageAdminMapper storageAdminMapper,
                               IdentityProvider identityProvider) {
        this.storageAdminRepository = storageAdminRepository;
        this.storageAdminMapper = storageAdminMapper;
        this.identityProvider = identityProvider;
    }

    public List<StorageAdminReadDTO> getAll() {
        return storageAdminMapper.toDtoList(storageAdminRepository.getAll());
    }

    public StorageAdminReadDTO getById(UUID id) {
        return storageAdminRepository.getById(id)
                .map(storageAdminMapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("StorageAdmin", id));
    }

    public void deleteById(UUID id) {
        storageAdminRepository.deleteById(id);
    }

    public void deleteAll() {
        storageAdminRepository.deleteAll();
    }

    public StorageAdminReadDTO update(StorageAdminUpdateDTO request) {
        StorageAdmin saved = storageAdminRepository.update(storageAdminMapper.toDomain(request));
        return storageAdminMapper.toDto(saved);
    }

    public StorageAdminReadDTO create(StorageAdminCreateDTO request) {
        identityProvider.addRole(request.authId().toString(), "STORAGE_ADMIN");

        return storageAdminMapper.toDto(storageAdminRepository
                .persist(storageAdminMapper.toDomain(request), request.authId()));
    }
}