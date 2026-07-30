package com.metropolitan.it355.ispit;

import com.metropolitan.it355.ispit.model.*;
import com.metropolitan.it355.ispit.repository.CourtRepository;
import com.metropolitan.it355.ispit.repository.ReservationRepository;
import com.metropolitan.it355.ispit.repository.UserRepository;
import com.metropolitan.it355.ispit.service.ReservationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalTime;

@SpringBootTest
public class ReservationServiceTests {
    @Autowired
    ReservationService reservationService;

    @Autowired
    UserRepository userRepository;
    @Autowired
    CourtRepository courtRepository;
    @Autowired
    ReservationRepository reservationRepository;

    @Test
    void reservationDurationLimit() {
        User u = new User(); u.setUsername("p1"); u.setPassword("x"); u.setRole(Role.PLAYER); userRepository.save(u);
        Court c = new Court(); c.setNumber("1"); c.setCourtType(CourtType.BETON); c.setHasLights(false); courtRepository.save(c);

        // 3 hour reservation - should throw
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            reservationService.createReservation(u, c.getId(), LocalDate.now(), LocalTime.of(10,0), LocalTime.of(13,0));
        });

        // valid 2 hour reservation should succeed
        Reservation r = reservationService.createReservation(u, c.getId(), LocalDate.now(), LocalTime.of(10,0), LocalTime.of(12,0));
        Assertions.assertNotNull(r.getId());
    }

    @Test
    void approveBlocksOverlapping() {
        User u1 = new User(); u1.setUsername("p2"); u1.setPassword("x"); u1.setRole(Role.PLAYER); userRepository.save(u1);
        User u2 = new User(); u2.setUsername("p3"); u2.setPassword("x"); u2.setRole(Role.PLAYER); userRepository.save(u2);
        Court c = new Court(); c.setNumber("2"); c.setCourtType(CourtType.SLJAKA); c.setHasLights(true); courtRepository.save(c);

        Reservation a = reservationService.createReservation(u1, c.getId(), LocalDate.now(), LocalTime.of(9,0), LocalTime.of(11,0));
        Reservation b = reservationService.createReservation(u2, c.getId(), LocalDate.now(), LocalTime.of(10,0), LocalTime.of(11,0));

        reservationService.updateStatus(a.getId(), ReservationStatus.APPROVED);

        Reservation refreshedB = reservationRepository.findById(b.getId()).orElseThrow();
        Assertions.assertEquals(ReservationStatus.REJECTED, refreshedB.getStatus());
    }
}
