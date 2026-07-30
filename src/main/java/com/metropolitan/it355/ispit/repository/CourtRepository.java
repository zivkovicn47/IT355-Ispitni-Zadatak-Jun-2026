package com.metropolitan.it355.ispit.repository;

import com.metropolitan.it355.ispit.model.Court;
import com.metropolitan.it355.ispit.model.CourtType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourtRepository extends JpaRepository<Court, Long> {
    List<Court> findByCourtType(CourtType type);
    List<Court> findByHasLights(boolean hasLights);
}
