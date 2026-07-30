package com.metropolitan.it355.ispit.service;

import com.metropolitan.it355.ispit.model.*;
import com.metropolitan.it355.ispit.repository.ReservationRepository;
import com.metropolitan.it355.ispit.repository.CourtRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final CourtRepository courtRepository;

    public ReservationService(ReservationRepository reservationRepository, CourtRepository courtRepository) {
        this.reservationRepository = reservationRepository;
        this.courtRepository = courtRepository;
    }

    public Reservation createReservation(User user, Long courtId, LocalDate date, LocalTime start, LocalTime end) {
        if (Duration.between(start, end).toHours() > 2 || !start.isBefore(end)) {
            throw new IllegalArgumentException("Reservation duration must be <= 2 hours and start < end");
        }
        Court court = courtRepository.findById(courtId).orElseThrow(() -> new IllegalArgumentException("Court not found"));

        // check overlap with APPROVED reservations
        List<Reservation> approved = reservationRepository.findByCourtAndDateAndStatus(court, date, ReservationStatus.APPROVED);
        for (Reservation r : approved) {
            if (timesOverlap(start, end, r.getStartTime(), r.getEndTime())) {
                throw new IllegalStateException("Court already booked for this time");
            }
        }

        Reservation res = new Reservation();
        res.setCourt(court);
        res.setUser(user);
        res.setDate(date);
        res.setStartTime(start);
        res.setEndTime(end);
        res.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(res);
    }

    private boolean timesOverlap(LocalTime aStart, LocalTime aEnd, LocalTime bStart, LocalTime bEnd) {
        return !aEnd.isBefore(bStart) && !aStart.isAfter(bEnd);
    }

    public List<Reservation> listReservations(ReservationStatus status) {
        if (status == null) return reservationRepository.findAll();
        return reservationRepository.findByStatus(status);
    }

    @Transactional
    public Reservation updateStatus(Long reservationId, ReservationStatus newStatus) {
        Reservation res = reservationRepository.findById(reservationId).orElseThrow(() -> new IllegalArgumentException("Reservation not found"));
        if (res.getStatus() == newStatus) return res;
        res.setStatus(newStatus);
        Reservation saved = reservationRepository.save(res);

        if (newStatus == ReservationStatus.APPROVED) {
            // reject overlapping pending requests
            List<Reservation> pendings = reservationRepository.findByCourtAndDate(res.getCourt(), res.getDate());
            for (Reservation p : pendings) {
                if (p.getId().equals(saved.getId())) continue;
                if (p.getStatus() == ReservationStatus.PENDING && timesOverlap(saved.getStartTime(), saved.getEndTime(), p.getStartTime(), p.getEndTime())) {
                    p.setStatus(ReservationStatus.REJECTED);
                    reservationRepository.save(p);
                }
            }
        }

        return saved;
    }
}
