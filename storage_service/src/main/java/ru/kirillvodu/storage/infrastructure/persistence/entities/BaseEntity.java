package ru.kirillvodu.storage.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Instant;
import java.util.UUID;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant created;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updated;

    @Column(name = "removed", nullable = false)
    private boolean removed;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        if (created == null) {
            created = now;
        }
        if (updated == null) {
            updated = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updated = Instant.now();
    }
}
