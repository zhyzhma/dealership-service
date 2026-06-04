package ru.kirillvodu.orders.infrastructure.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import ru.kirillvodu.orders.application.abstactions.security.CurrentUserProvider;
import java.util.UUID;

@Component
public class KeycloakCurrentUserProvider implements CurrentUserProvider {

    @Override
    public UUID getCurrentUserAuthentificationId() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return UUID.fromString(jwt.getSubject());
    }
}
