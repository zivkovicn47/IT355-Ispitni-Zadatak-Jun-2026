package com.metropolitan.it355.ispit.controller;

import com.metropolitan.it355.ispit.model.Reservation;
import com.metropolitan.it355.ispit.model.ReservationStatus;
import com.metropolitan.it355.ispit.model.User;
import com.metropolitan.it355.ispit.repository.UserRepository;
import com.metropolitan.it355.ispit.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;
    private final UserRepository userRepository;

    public ReservationController(ReservationService reservationService, UserRepository userRepository) {
        this.reservationService = reservationService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(@AuthenticationPrincipal UserDetails principal, @Valid @RequestBody CreateRequest req) {
        User user = userRepository.findByUsername(principal.getUsername()).orElseThrow();
        try {
            Reservation r = reservationService.createReservation(user, req.courtId, LocalDate.parse(req.date), LocalTime.parse(req.start), LocalTime.parse(req.end));
            return ResponseEntity.ok(r);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public List<Reservation> list(@RequestParam(required = false) ReservationStatus status) {
        return reservationService.listReservations(status);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @RequestParam ReservationStatus status) {
        try {
            return ResponseEntity.ok(reservationService.updateStatus(id, status));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    public static class CreateRequest {
        @NotNull
        public Long courtId;

        @NotBlank
        public String date;

        @NotBlank
        public String start;

        @NotBlank
        public String end;
    }
}
