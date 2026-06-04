package ru.kirillvodu.orders.application.abstactions.security;

import java.util.UUID;

public interface CurrentUserProvider {
    UUID getCurrentUserAuthentificationId();
}
