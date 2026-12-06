package fr.telecare.interventions;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.slf4j.*;

@Service
class AlertSynchronization {
    private static final Logger log = LoggerFactory.getLogger(AlertSynchronization.class);
    final InterventionService service;
    final Alertes alertes;
    final Remote remote;
    AlertSynchronization(InterventionService service, Alertes alertes, Remote remote) {
        this.service = service;
        this.alertes = alertes;
        this.remote = remote;
    }

    // Called after the service transaction has committed. A durable flag permits replay.
    synchronized Intervention deliver(Intervention i) {
        if (i.aSynchroniser) {
            remote.read("alertes", () -> { alertes.sync(i.alertId); return true; });
            service.acknowledged(i.id, i.statut);
        }
        return i;
    }
    @Scheduled(fixedDelay=4000)
    void reconcile() {
        for (Intervention i : service.pending()) {
            try { deliver(i); }
            catch (RuntimeException e) { log.warn("Synchronisation intervention {} reportée : {}", i.id, e.getMessage()); }
        }
    }
}
