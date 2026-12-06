package fr.telecare.interventions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
record AlertView(Long id, Long beneficiaryId, Long protocolId, String type, Instant dateDeclenchement, String statut) {}
