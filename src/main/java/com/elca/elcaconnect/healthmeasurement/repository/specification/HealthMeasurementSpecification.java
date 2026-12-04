package com.elca.elcaconnect.healthmeasurement.repository.specification;

import com.elca.elcaconnect.healthmeasurement.entity.HealthMeasurement;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HealthMeasurementSpecification {
    public static Specification<HealthMeasurement> byFilters(
            UUID elderProfileId,
            Instant from,
            Instant to
    ) {
        return Specification
                .where(hasElderProfileId(elderProfileId))
                .and(measuredFrom(from))
                .and(measuredTo(to));
    }

    private static Specification<HealthMeasurement> hasElderProfileId(
            UUID elderProfileId
    ) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("elderProfile").get("id"),
                        elderProfileId
                );
    }

    private static Specification<HealthMeasurement> measuredFrom(
            Instant from
    ) {
        return (root, query, criteriaBuilder) -> {
            if (from == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.greaterThanOrEqualTo(
                    root.get("measuredAt"),
                    from
            );
        };
    }

    private static Specification<HealthMeasurement> measuredTo(
            Instant to
    ) {
        return (root, query, criteriaBuilder) -> {
            if (to == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.lessThanOrEqualTo(
                    root.get("measuredAt"),
                    to
            );
        };
    }
}
