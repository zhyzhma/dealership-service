package ru.kirillvodu.storage.infrastructure.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import ru.kirillvodu.storage.application.abstactions.security.CurrentUserProvider;
import ru.kirillvodu.storage.infrastructure.persistence.entities.StorageAdminEntity;
import ru.kirillvodu.storage.infrastructure.persistence.repositories.StorageAdminEntityRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class KeycloakCurrentUserProvider implements CurrentUserProvider {
    private final StorageAdminEntityRepository storageAdminEntityRepository;

    public KeycloakCurrentUserProvider(
                                       StorageAdminEntityRepository storageAdminEntityRepository) {
        this.storageAdminEntityRepository = storageAdminEntityRepository;
    }
    @Override
    public UUID getCurrentUserAuthentificationId() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        syncUser(jwt);
        return UUID.fromString(jwt.getSubject());
    }

    private void syncUser(Jwt jwt) {
        UUID keycloakId = UUID.fromString(jwt.getSubject());
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) realmAccess.get("roles");
        for (String role : roles) {
            switch (role) {
                case "STORAGE_ADMIN":
                    storageAdminEntityRepository.findByKeycloakId(keycloakId)
                            .orElseGet(() -> storageAdminEntityRepository
                                    .save(new StorageAdminEntity(keycloakId)));
                    break;
            }
        }
    }
}
