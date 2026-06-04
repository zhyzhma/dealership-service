package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import ru.kirillvodu.orders.domain.accounts.Account;
import ru.kirillvodu.orders.domain.users.Client;
import ru.kirillvodu.orders.domain.value_objects.Money;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientEntity extends BaseEntity {
    @Column(name = "account_balance", nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "keycloak_id", nullable = false)
    private UUID keycloakId;

    public Client toDomain() {
        Account account = new Account();
        if (balance != null && balance.compareTo(BigDecimal.ZERO) > 0) {
            account.Deposit(new Money(balance));
        }
        return new Client(getId(), account);
    }

    public static ClientEntity fromDomain(Client client, UUID keycloakId) {
        ClientEntity entity = ClientEntity.builder()
                .keycloakId(keycloakId)
                .balance(client.account().getBalance().getValue())
                .build();
        entity.setId(client.id());
        entity.setRemoved(false);
        return entity;
    }
}
