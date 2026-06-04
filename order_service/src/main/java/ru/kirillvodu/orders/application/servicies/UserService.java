package ru.kirillvodu.orders.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.orders.application.abstactions.security.IdentityProvider;
import ru.kirillvodu.orders.application.contracts.DTO.read.UserReadDto;

import java.util.UUID;

@Service
public class UserService {
    private final IdentityProvider identityProvider;

    public UserService(IdentityProvider identityProvider) {
        this.identityProvider = identityProvider;
    }

    public UserReadDto createUser(String username, String password) {
        String authId = identityProvider.createUser(username, password);
        return new UserReadDto(UUID.fromString(authId), username);
    }
}
