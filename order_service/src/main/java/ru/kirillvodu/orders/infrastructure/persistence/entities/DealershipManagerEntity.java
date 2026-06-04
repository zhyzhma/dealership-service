package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import ru.kirillvodu.orders.domain.users.DealershipManager;

import java.util.UUID;

@Entity
@Table(name = "dealership_managers")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class DealershipManagerEntity extends BaseEntity {
    @Column(name = "keycloak_id", nullable = false)
    private UUID keycloakId;

    public DealershipManager toDomain() {
        return new DealershipManager(getId());
    }

    public static DealershipManagerEntity fromDomain(DealershipManager manager, UUID keycloakId) {
        DealershipManagerEntity entity = DealershipManagerEntity.builder()
                .keycloakId(keycloakId)
                .build();
        entity.setId(manager.id());
        entity.setRemoved(false);
        return entity;
    }
}
