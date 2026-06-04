package ru.kirillvodu.orders.infrastructure.persistence.specifications;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.kirillvodu.orders.application.filters.BasicConfigurationFilter;
import ru.kirillvodu.orders.infrastructure.persistence.entities.BasicConfigurationEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class BasicConfigurationSpecifications {
    private BasicConfigurationSpecifications() {
    }

    public static Specification<BasicConfigurationEntity> byFilter(BasicConfigurationFilter filter) {
        return Specification.where(notRemoved())
                .and(hasCarModels(filter.models()))
                .and(hasEquipmentNodes(filter.equipmentNodeIds()));
    }

    public static Specification<BasicConfigurationEntity> notRemoved() {
        return (root, query, cb) -> cb.isFalse(root.get("removed"));
    }

    public static Specification<BasicConfigurationEntity> hasCarModels(List<UUID> modelIds) {
        return (root, query, cb) -> {
            if (modelIds == null || modelIds.isEmpty()) {
                return cb.conjunction();
            }
            return root.get("carModel").get("id").in(modelIds);
        };
    }

    public static Specification<BasicConfigurationEntity> hasEquipmentNodes(List<UUID> equipmentNodeIds) {
        return (root, query, cb) -> {
            if (equipmentNodeIds == null || equipmentNodeIds.isEmpty()) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();
            for (UUID equipmentNodeId : equipmentNodeIds) {
                predicates.add(cb.or(
                        cb.equal(root.get("engine").get("id"), equipmentNodeId),
                        cb.equal(root.get("bodywork").get("id"), equipmentNodeId),
                        cb.equal(root.get("interior").get("id"), equipmentNodeId),
                        cb.equal(root.get("steeringWheel").get("id"), equipmentNodeId),
                        cb.equal(root.get("transmission").get("id"), equipmentNodeId),
                        cb.equal(root.get("wheels").get("id"), equipmentNodeId)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
