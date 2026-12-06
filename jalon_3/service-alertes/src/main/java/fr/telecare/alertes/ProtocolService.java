package fr.telecare.alertes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;

@Service
@Transactional
class ProtocolService {
    private final ProtocolRepository repo;
    private final AlertRepository alerts;
    ProtocolService(ProtocolRepository repo, AlertRepository alerts) {
        this.repo = repo;
        this.alerts = alerts;
    }
    List<Protocol> list() { return repo.findAll(); }
    Protocol get(long id) { return repo.findById(id).orElseThrow(() -> Errors.missing("Protocol")); }
    Protocol save(Long id, ProtocolInput input) {
        Protocol entity = id == null ? new Protocol() : get(id);
        if (entity.id != null && !entity.type.equals(input.type()) && alerts.existsByProtocolId(entity.id)) throw Errors.conflict("Protocole utilisé");
        entity.type = input.type();
        entity.etapes = input.etapes();
        entity.niveauPriorite = input.niveauPriorite();
        return repo.save(entity);
    }
    void delete(long id) {
        if (alerts.existsByProtocolId(id)) throw Errors.conflict("Protocole utilisé");
        repo.delete(get(id));
    }
}
