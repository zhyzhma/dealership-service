package ru.kirillvodu.orders.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import ru.kirillvodu.orders.domain.users.SystemAdmin;

import java.util.UUID;

@Entity
@Table(name = "system_admins")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class SystemAdminEntity extends BaseEntity{
    @Column(name = "keycloak_id", nullable = false)
    private UUID keycloakId;

    public SystemAdmin toDomain() {
        return new SystemAdmin(getId());
    }

    public static SystemAdminEntity fromDomain(SystemAdmin admin, UUID keycloakId) {
        SystemAdminEntity entity = SystemAdminEntity.builder()
                .keycloakId(keycloakId)
                .build();
        entity.setId(admin.id());
        entity.setRemoved(false);
        return entity;
    }
}
