package ru.kirillvodu.storage.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.kirillvodu.storage.domain.orders.AssemblyOrder;
import ru.kirillvodu.storage.domain.enums.AssemblyOrderStatus;

import java.util.UUID;

@Entity
@Table(name = "assembly_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssemblyOrderEntity extends BaseEntity {

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "order_type", nullable = false)
    private String orderType;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private AssemblyOrderStatus status = AssemblyOrderStatus.CREATED;

    public AssemblyOrder toDomain() {
        return AssemblyOrder.reconstruct(getId(), orderId, orderType, status);
    }

    public static AssemblyOrderEntity fromDomain(AssemblyOrder assemblyOrder) {
        AssemblyOrderEntity entity = AssemblyOrderEntity.builder()
                .orderId(assemblyOrder.getOrderId())
                .orderType(assemblyOrder.getOrderType())
                .status(assemblyOrder.getStatus())
                .build();
        entity.setId(assemblyOrder.getId());
        entity.setRemoved(false);
        return entity;
    }
}
