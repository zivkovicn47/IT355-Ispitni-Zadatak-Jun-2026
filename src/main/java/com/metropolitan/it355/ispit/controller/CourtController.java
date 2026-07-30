package com.metropolitan.it355.ispit.controller;

import com.metropolitan.it355.ispit.model.Court;
import com.metropolitan.it355.ispit.model.CourtType;
import com.metropolitan.it355.ispit.repository.CourtRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courts")
public class CourtController {
    private final CourtRepository courtRepository;

    public CourtController(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    @GetMapping
    public List<Court> listAll(@RequestParam(required = false) CourtType type, @RequestParam(required = false) Boolean hasLights) {
        if (type != null) return courtRepository.findByCourtType(type);
        if (hasLights != null) return courtRepository.findByHasLights(hasLights);
        return courtRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Court> get(@PathVariable Long id) {
        return courtRepository.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public Court create(@RequestBody Court court) {
        return courtRepository.save(court);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Court> update(@PathVariable Long id, @RequestBody Court update) {
        return courtRepository.findById(id).map(c -> {
            c.setCourtType(update.getCourtType());
            c.setDescription(update.getDescription());
            c.setHasLights(update.isHasLights());
            c.setNumber(update.getNumber());
            return ResponseEntity.ok(courtRepository.save(c));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!courtRepository.existsById(id)) return ResponseEntity.notFound().build();
        courtRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
