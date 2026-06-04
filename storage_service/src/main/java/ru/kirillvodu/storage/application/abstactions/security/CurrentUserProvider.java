package ru.kirillvodu.storage.application.abstactions.security;

import java.util.UUID;

public interface CurrentUserProvider {
    UUID getCurrentUserAuthentificationId();
}
