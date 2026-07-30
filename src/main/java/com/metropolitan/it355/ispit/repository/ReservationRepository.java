package com.metropolitan.it355.ispit.repository;

import com.metropolitan.it355.ispit.model.Court;
import com.metropolitan.it355.ispit.model.Reservation;
import com.metropolitan.it355.ispit.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCourtAndDateAndStatus(Court court, LocalDate date, ReservationStatus status);
    List<Reservation> findByCourtAndDate(Court court, LocalDate date);
    List<Reservation> findByStatus(ReservationStatus status);
}
