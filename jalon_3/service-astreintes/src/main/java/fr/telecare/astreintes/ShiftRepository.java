package fr.telecare.astreintes;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.Instant;

interface ShiftRepository extends JpaRepository<Shift, Long> {
    List<Shift> findByDebutLessThanEqualAndFinGreaterThan(Instant at, Instant sameInstant);
}
