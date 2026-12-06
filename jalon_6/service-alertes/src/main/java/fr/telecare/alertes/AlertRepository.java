package fr.telecare.alertes;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.Instant;

interface AlertRepository extends JpaRepository<Alert, Long> {
    boolean existsByProtocolId(Long protocolId);
}
