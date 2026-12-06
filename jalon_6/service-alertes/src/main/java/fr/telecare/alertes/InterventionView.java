package fr.telecare.alertes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
record InterventionView(Long id, Long alertId, Long assistantId, Instant heureArrivee, String compteRendu, String statut) {}
