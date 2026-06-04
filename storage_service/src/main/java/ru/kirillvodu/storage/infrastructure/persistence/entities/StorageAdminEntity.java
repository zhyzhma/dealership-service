package ru.kirillvodu.storage.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import ru.kirillvodu.storage.domain.StorageAdmin;

import java.util.UUID;

@Entity
@Table(name = "storage_admins")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class StorageAdminEntity extends BaseEntity {
    @Column(name = "keycloak_id", nullable = false)
    private UUID keycloakId;

    public StorageAdmin toDomain() {
        return new StorageAdmin(getId());
    }

    public static StorageAdminEntity fromDomain(StorageAdmin admin, UUID keycloakId) {
        StorageAdminEntity entity = StorageAdminEntity.builder()
                .keycloakId(keycloakId)
                .build();
        entity.setId(admin.id());
        entity.setRemoved(false);
        return entity;
    }
}
