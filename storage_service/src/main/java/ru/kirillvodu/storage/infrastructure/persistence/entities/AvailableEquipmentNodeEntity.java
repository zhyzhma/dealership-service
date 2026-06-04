package ru.kirillvodu.storage.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import ru.kirillvodu.storage.domain.EquipmentNodeQuantity;

import java.util.UUID;

@Entity
@Table(name = "available_equipment_nodes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailableEquipmentNodeEntity extends BaseEntity {
    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "in_storage", nullable = false)
    private Integer inStorage;

    @Column(name = "reserved", nullable = false)
    private Integer reserved;

    @Column(name = "node_id", nullable = false)
    private UUID nodeId;

    public EquipmentNodeQuantity toDomain() {
        return new EquipmentNodeQuantity(getId(), nodeId, type, inStorage, reserved);
    }

    public static AvailableEquipmentNodeEntity fromDomain(EquipmentNodeQuantity node) {
        AvailableEquipmentNodeEntity entity = AvailableEquipmentNodeEntity.builder()
                .nodeId(node.nodeId())
                .type(node.type())
                .inStorage(node.inStorage())
                .reserved(node.reserved())
                .build();
        entity.setId(node.id());
        entity.setRemoved(false);
        return entity;
    }
}
