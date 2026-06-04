package ru.kirillvodu.orders.presentation.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import ru.kirillvodu.orders.application.abstactions.repositories.AuthentificationRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.AvailableCarOrderRepository;
import ru.kirillvodu.orders.application.abstactions.repositories.CustomCarOrderRepository;

import java.util.UUID;



@Component
public class OrderAuthenticator {
    private final AvailableCarOrderRepository availableCarOrderRepository;
    private final CustomCarOrderRepository customCarOrderRepository;
    private final AuthentificationRepository authentificationRepository;

    public OrderAuthenticator(AvailableCarOrderRepository availableCarOrderRepository,
                               CustomCarOrderRepository customCarOrderRepository,
                               AuthentificationRepository authentificationRepository) {
        this.availableCarOrderRepository = availableCarOrderRepository;
        this.customCarOrderRepository = customCarOrderRepository;
        this.authentificationRepository = authentificationRepository;
    }

    public boolean availableCarOrderBelongsToClient(UUID orderId) {
        var authentification = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentification.getPrincipal();
        String subject = jwt.getSubject();
        return availableCarOrderRepository.getById(orderId)
                .map(order -> authentificationRepository
                        .getClientAuthentificationId(order.getClient().id())
                        .map(uuid -> uuid.toString().equals(subject))
                        .orElse(false)
                )
                .orElse(false);
    }

    public boolean customCarOrderBelongsToClient(UUID orderId) {
        var authentification = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentification.getPrincipal();
        String subject = jwt.getSubject();
        return customCarOrderRepository.getById(orderId)
                .map(order -> authentificationRepository
                        .getClientAuthentificationId(order.getClient().id())
                        .map(uuid -> uuid.toString().equals(subject))
                        .orElse(false)
                )
                .orElse(false);
    }
}
