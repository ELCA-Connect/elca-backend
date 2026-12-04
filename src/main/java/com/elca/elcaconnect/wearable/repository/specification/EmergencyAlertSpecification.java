package com.elca.elcaconnect.wearable.repository.specification;

import com.elca.elcaconnect.wearable.entity.EmergencyAlert;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertStatus;
import com.elca.elcaconnect.wearable.enums.EmergencyAlertType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmergencyAlertSpecification {
    public static Specification<EmergencyAlert> byFilters(
            UUID elderProfileId,
            EmergencyAlertStatus status,
            EmergencyAlertType eventType
    ) {
        return Specification
                .where(hasElderProfileId(elderProfileId))
                .and(hasStatus(status))
                .and(hasEventType(eventType));
    }

    private static Specification<EmergencyAlert> hasElderProfileId(
            UUID elderProfileId
    ) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("elderProfile").get("id"),
                        elderProfileId
                );
    }

    private static Specification<EmergencyAlert> hasStatus(
            EmergencyAlertStatus status
    ) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get("status"),
                    status
            );
        };
    }

    private static Specification<EmergencyAlert> hasEventType(
            EmergencyAlertType eventType
    ) {
        return (root, query, criteriaBuilder) -> {
            if (eventType == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get("eventType"),
                    eventType
            );
        };
    }
}
