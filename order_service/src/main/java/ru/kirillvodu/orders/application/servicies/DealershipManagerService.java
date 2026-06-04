package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.repositories.DealershipManagerRepository;
import ru.kirillvodu.orders.application.abstactions.security.IdentityProvider;
import ru.kirillvodu.orders.application.contracts.DTO.create.DealershipManagerCreateDTO;
import ru.kirillvodu.orders.application.contracts.DTO.read.DealershipManagerReadDTO;
import ru.kirillvodu.orders.application.contracts.DTO.update.DealershipManagerUpdateDTO;
import ru.kirillvodu.orders.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.orders.application.mappers.DealershipManagerMapper;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.List;
import java.util.UUID;

@Service
public class DealershipManagerService {
    private final DealershipManagerRepository dealershipManagerRepository;
    private final DealershipManagerMapper dealershipManagerMapper;
    private final IdentityProvider identityProvider;

    public DealershipManagerService(DealershipManagerRepository dealershipManagerRepository,
                                    DealershipManagerMapper dealershipManagerMapper,
                                    IdentityProvider identityProvider) {
        this.dealershipManagerRepository = dealershipManagerRepository;
        this.dealershipManagerMapper = dealershipManagerMapper;
        this.identityProvider = identityProvider;
    }

    public List<DealershipManagerReadDTO> getAll() {
        return dealershipManagerMapper.toDtoList(dealershipManagerRepository.getAll());
    }

    public DealershipManagerReadDTO getById(UUID id) {
        return dealershipManagerRepository.getById(id)
                .map(dealershipManagerMapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("DealershipManager", id));
    }

    public void deleteById(UUID id) {
        dealershipManagerRepository.deleteById(id);
    }

    public void deleteAll() {
        dealershipManagerRepository.deleteAll();
    }

    public DealershipManagerReadDTO update(DealershipManagerUpdateDTO request) {
        DealershipManager saved = dealershipManagerRepository.update(dealershipManagerMapper.toDomain(request));
        return dealershipManagerMapper.toDto(saved);
    }

    public DealershipManagerReadDTO create(DealershipManagerCreateDTO request) {
        identityProvider.addRole(request.authId().toString(), "DEALERSHIP_MANAGER");

        return dealershipManagerMapper.toDto(dealershipManagerRepository
                .persist(dealershipManagerMapper.toDomain(request), request.authId()));
    }
}
