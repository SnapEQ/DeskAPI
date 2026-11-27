package com.team1.deskapi.desk.service;

import com.team1.deskapi.desk.domain.enums.ReservationStatus;
import com.team1.deskapi.desk.dtos.common.PageResult;
import com.team1.deskapi.desk.dtos.reservation.CreateReservationRequest;
import com.team1.deskapi.desk.dtos.reservation.FullUpdateReservationRequest;
import com.team1.deskapi.desk.dtos.reservation.PartialUpdateReservationRequest;
import com.team1.deskapi.desk.dtos.reservation.ReservationResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationService {

    ReservationResponse createReservation(CreateReservationRequest request, UUID userId);

    ReservationResponse getReservationById(UUID id);

    Optional<ReservationResponse> getCurrentReservation(UUID userId);

    PageResult<ReservationResponse> getReservations(
            UUID userId,
            LocalDate from,
            LocalDate to,
            List<ReservationStatus> statuses,
            Pageable pageable
    );

    ReservationResponse updateReservation(UUID reservationId, FullUpdateReservationRequest request);

    ReservationResponse updateReservation(UUID reservationId, PartialUpdateReservationRequest request);

    ReservationResponse cancelReservation(UUID reservationId);
}
