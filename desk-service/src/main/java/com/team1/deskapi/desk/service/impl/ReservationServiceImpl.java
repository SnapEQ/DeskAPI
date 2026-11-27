package com.team1.deskapi.desk.service.impl;

import com.team1.deskapi.desk.domain.Desk;
import com.team1.deskapi.desk.domain.Reservation;
import com.team1.deskapi.desk.domain.enums.ReservationStatus;
import com.team1.deskapi.desk.dtos.common.PageResult;
import com.team1.deskapi.desk.dtos.reservation.CreateReservationRequest;
import com.team1.deskapi.desk.dtos.reservation.FullUpdateReservationRequest;
import com.team1.deskapi.desk.dtos.reservation.PartialUpdateReservationRequest;
import com.team1.deskapi.desk.dtos.reservation.ReservationResponse;
import com.team1.deskapi.desk.exceptions.ConflictException;
import com.team1.deskapi.desk.exceptions.DuplicateResourceException;
import com.team1.deskapi.desk.exceptions.InvalidRequestException;
import com.team1.deskapi.desk.exceptions.ResourceNotFoundException;
import com.team1.deskapi.desk.mappers.ReservationMapper;
import com.team1.deskapi.desk.repository.DeskRepository;
import com.team1.deskapi.desk.repository.ReservationRepository;
import com.team1.deskapi.desk.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.team1.deskapi.desk.specifications.ReservationSpecification.hasStatuses;
import static com.team1.deskapi.desk.specifications.ReservationSpecification.hasUserId;
import static com.team1.deskapi.desk.specifications.ReservationSpecification.reservationDateBetween;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final DeskRepository deskRepository;
    private final ReservationMapper reservationMapper;
    private final Clock clock;

    private static final String RESERVATION_NOT_FOUND = "Reservation not found";
    private static final String RESERVATION_DESK_ALREADY_EXISTS = "Reservation for that desk already exists";
    private static final String RESERVATION_DATE_ALREADY_EXISTS = "Reservation for that date already exists";

    @Override
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request, UUID userId) {

        Desk desk = ensureDeskExists(request.deskId());
        ensureDeskIsActive(desk);
        ensureNoConflictingReservation(
                desk.getId(),
                request.reservationDate(),
                userId
        );

        Reservation reservation = reservationMapper.toReservation(request, desk, userId);
        reservationRepository.save(reservation);

        return reservationMapper.toReservationResponse(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESERVATION_NOT_FOUND));

        return reservationMapper.toReservationResponse(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReservationResponse> getCurrentReservation(UUID userId) {
        LocalDate today = LocalDate.now(clock);

        Optional<Reservation> reservation = reservationRepository.findByUserIdAndReservationDateAndStatus(
                userId,
                today,
                ReservationStatus.BOOKED
        );

        return reservation.map(reservationMapper::toReservationResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<ReservationResponse> getReservations(
            UUID userId,
            LocalDate from,
            LocalDate to,
            List<ReservationStatus> statuses,
            Pageable pageable
    ) {
        ensureValidDateRange(from, to);

        Specification<Reservation> specification = Specification.allOf(
                hasStatuses(statuses),
                hasUserId(userId),
                reservationDateBetween(from, to)
        );

        Page<Reservation> reservations = reservationRepository.findAll(specification, pageable);
        return PageResult.from(reservations.map(reservationMapper::toReservationResponse));

    }

    @Override
    @Transactional
    public ReservationResponse updateReservation(UUID reservationId, FullUpdateReservationRequest request) {

        Reservation reservation = ensureReservationExistsAndIsBooked(reservationId);
        LocalDate today = LocalDate.now(clock);
        ensureValidDateForUpdate(reservation.getReservationDate(), today);

        Desk desk = ensureDeskExists(request.deskId());
        ensureDeskIsActive(desk);

        ensureNoConflictingReservation(
                desk.getId(),
                request.reservationDate(),
                reservation.getUserId(),
                reservationId
        );

        reservationMapper.update(request, reservation);

        reservation.setDesk(desk);

        reservationRepository.flush();

        return reservationMapper.toReservationResponse(reservation);
    }

    @Override
    @Transactional
    public ReservationResponse updateReservation(UUID reservationId, PartialUpdateReservationRequest request) {

        ensurePatchHasChanges(request);

        Reservation reservation = ensureReservationExistsAndIsBooked(reservationId);
        LocalDate today = LocalDate.now(clock);

        LocalDate date = request.reservationDate() == null ? reservation.getReservationDate() : request.reservationDate();

        ensureValidDateForUpdate(reservation.getReservationDate(), today);

        Desk desk = request.deskId() == null ? reservation.getDesk() : ensureDeskExists(request.deskId()); //lock here not needed
        ensureDeskIsActive(desk);

        ensureNoConflictingReservation(
                desk.getId(),
                date,
                reservation.getUserId(),
                reservationId
        );

        reservationMapper.update(request, reservation);

        reservation.setDesk(desk);

        reservationRepository.flush();

        return reservationMapper.toReservationResponse(reservation);
    }

    @Override
    @Transactional
    public ReservationResponse cancelReservation(UUID reservationId) {
        Reservation reservation = ensureReservationExistsAndIsBooked(reservationId);
        Instant now = Instant.now(clock);
        ensureValidDateForCancel(reservation.getReservationDate(), LocalDate.now(clock));
        reservation.cancel(now);
        reservationRepository.flush();
        return reservationMapper.toReservationResponse(reservation);
    }

    private void ensureNoConflictingReservation(
            UUID deskId,
            LocalDate reservationDate,
            UUID userId
    ) {
        if (reservationRepository.existsByDeskIdAndReservationDateAndStatus(
                deskId,
                reservationDate,
                ReservationStatus.BOOKED
        )) {
            throw new DuplicateResourceException(RESERVATION_DESK_ALREADY_EXISTS);
        }

        if (reservationRepository.existsByUserIdAndReservationDateAndStatus(
                userId,
                reservationDate,
                ReservationStatus.BOOKED
        )) {
            throw new DuplicateResourceException(RESERVATION_DATE_ALREADY_EXISTS);
        }
    }

    private void ensureNoConflictingReservation(
            UUID deskId,
            LocalDate reservationDate,
            UUID userId,
            UUID reservationId
    ) {
        if (reservationRepository.existsByDeskIdAndReservationDateAndStatusAndIdNot(
                deskId,
                reservationDate,
                ReservationStatus.BOOKED,
                reservationId
        )) {
            throw new DuplicateResourceException(RESERVATION_DESK_ALREADY_EXISTS);
        }

        if (reservationRepository.existsByUserIdAndReservationDateAndStatusAndIdNot(
                userId,
                reservationDate,
                ReservationStatus.BOOKED,
                reservationId
        )) {
            throw new DuplicateResourceException(RESERVATION_DATE_ALREADY_EXISTS);
        }
    }

    private Desk ensureDeskExists(UUID deskId) {
        return deskRepository.findForShareById(deskId)
                .orElseThrow(() -> new ResourceNotFoundException("Desk not found"));
    }

    private void ensureDeskIsActive(Desk desk) {
        if (!desk.isActive()) {
            throw new ConflictException("Desk is inactive");
        }
    }

    private Reservation ensureReservationExistsAndIsBooked(UUID reservationId) {

        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException(RESERVATION_NOT_FOUND));

        if (!res.isBooked()) {
            throw new ConflictException("Reservation is cancelled");
        }

        return res;
    }

    private void ensureValidDateForUpdate(LocalDate reservationDate, LocalDate today) {
        if (!reservationDate.isAfter(today)) {
            throw new ConflictException("Only future reservations can be updated");
        }
    }

    private void ensureValidDateForCancel(LocalDate reservationDate, LocalDate today) {
        if (reservationDate.isBefore(today)) {
            throw new ConflictException("Past reservations cannot be cancelled");
        }
    }

    private void ensurePatchHasChanges(PartialUpdateReservationRequest request) {
        if (request.deskId() == null && request.reservationDate() == null) {
            throw new InvalidRequestException("At least one reservation field must be provided");
        }
    }

    private void ensureValidDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidRequestException("Invalid date range");
        }
    }
}
