package com.team1.deskapi.desk.specifications;

import com.team1.deskapi.desk.domain.Reservation;
import com.team1.deskapi.desk.domain.enums.ReservationStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReservationSpecification {

    private static final String RESERVATION_DATE = "reservationDate";

    public static Specification<Reservation> reservationDateBetween(
            LocalDate from,
            LocalDate to
    ) {
        return (root, query, cb) -> {
            if (from == null && to == null) {
                return cb.conjunction();
            }

            if (from == null) {
                return cb.lessThanOrEqualTo(
                        root.get(RESERVATION_DATE),
                        to
                );
            }

            if (to == null) {
                return cb.greaterThanOrEqualTo(
                        root.get(RESERVATION_DATE),
                        from
                );
            }

            return cb.and(
                    cb.greaterThanOrEqualTo(
                            root.get(RESERVATION_DATE),
                            from
                    ),
                    cb.lessThanOrEqualTo(
                            root.get(RESERVATION_DATE),
                            to
                    )
            );
        };
    }

    public static Specification<Reservation> hasStatuses(Collection<ReservationStatus> statuses) {
        return (root, query, cb) -> {
            if (statuses == null || statuses.isEmpty()) {
                return cb.conjunction();
            }

            return root.<ReservationStatus>get("status").in(statuses);
        };
    }

    public static Specification<Reservation> hasUserId(UUID userId) {
        return (root, query, cb) -> {
            if (userId == null) {
                return cb.conjunction();
            }

            return cb.equal(root.get("userId"), userId);
        };
    }
}
