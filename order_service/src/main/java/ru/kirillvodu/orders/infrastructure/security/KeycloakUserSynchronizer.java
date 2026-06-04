package ru.kirillvodu.orders.infrastructure.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import ru.kirillvodu.orders.application.abstactions.security.UserSynchronizer;
import ru.kirillvodu.orders.infrastructure.persistence.entities.ClientEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.DealershipManagerEntity;
import ru.kirillvodu.orders.infrastructure.persistence.entities.SystemAdminEntity;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.ClientEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.DealershipManagerEntityRepository;
import ru.kirillvodu.orders.infrastructure.persistence.repositories.SystemAdminEntityRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class KeycloakUserSynchronizer implements UserSynchronizer {
    private final ClientEntityRepository clientEntityRepository;
    private final DealershipManagerEntityRepository dealershipManagerEntityRepository;
    private final SystemAdminEntityRepository systemAdminEntityRepository;

    public KeycloakUserSynchronizer(ClientEntityRepository clientEntityRepository,
                                       DealershipManagerEntityRepository dealershipManagerEntityRepository,
                                       SystemAdminEntityRepository systemAdminEntityRepository) {
        this.clientEntityRepository = clientEntityRepository;
        this.dealershipManagerEntityRepository = dealershipManagerEntityRepository;
        this.systemAdminEntityRepository = systemAdminEntityRepository;
    }

    public void synchronizeUser() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        UUID keycloakId = UUID.fromString(jwt.getSubject());
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) realmAccess.get("roles");
        for (String role : roles) {
            switch (role) {
                case "CLIENT":
                    clientEntityRepository.findByKeycloakId(keycloakId)
                            .orElseGet(() -> clientEntityRepository
                                    .save(new ClientEntity(new BigDecimal("0.00"), keycloakId)));
                    break;
                case "DEALERSHIP_MANAGER":
                    dealershipManagerEntityRepository.findByKeycloakId(keycloakId)
                            .orElseGet(() -> dealershipManagerEntityRepository
                                    .save(new DealershipManagerEntity(keycloakId)));
                    break;
                case "SYSTEM_ADMIN":
                    systemAdminEntityRepository.findByKeycloakId(keycloakId)
                            .orElseGet(() -> systemAdminEntityRepository
                                    .save(new SystemAdminEntity(keycloakId)));
                    break;
            }
        }
    }
}
