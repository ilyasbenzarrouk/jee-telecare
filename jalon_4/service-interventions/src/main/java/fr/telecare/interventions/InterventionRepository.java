package fr.telecare.interventions;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.Instant;

interface InterventionRepository extends JpaRepository<Intervention, Long> {
    Optional<Intervention> findByAlertId(Long alertId);
    List<Intervention> findByASynchroniserTrue();
}
