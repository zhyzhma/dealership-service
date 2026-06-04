package ru.kirillvodu.orders.application.abstactions.security;

public interface IdentityProvider {
    String createUser(String username, String password);
    void addRole(String authId, String role);
}
