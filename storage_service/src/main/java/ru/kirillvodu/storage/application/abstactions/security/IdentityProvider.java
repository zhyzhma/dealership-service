package ru.kirillvodu.storage.application.abstactions.security;

public interface IdentityProvider {
    String createUser(String username, String password);
    void addRole(String authId, String role);
}
