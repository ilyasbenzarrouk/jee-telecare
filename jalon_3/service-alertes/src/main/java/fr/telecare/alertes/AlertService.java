package fr.telecare.alertes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;

@Service
@Transactional
class AlertService {
    private final AlertRepository repo;

    AlertService(AlertRepository repo) {
        this.repo = repo;

    }
    List<Alert> list() { return repo.findAll(); }
    Alert get(long id) { return repo.findById(id).orElseThrow(() -> Errors.missing("Alert")); }
    Alert save(Long id, AlertInput input) {
        Alert entity = id == null ? new Alert() : get(id);
        if (entity.id == null) entity.statut = "DECLENCHEE";
        entity.beneficiaryId = input.beneficiaryId();
        entity.protocolId = input.protocolId();
        entity.type = input.type();
        entity.gravite = input.gravite();
        entity.dateDeclenchement = input.dateDeclenchement();
        return repo.save(entity);
    }
    void delete(long id) {

        repo.delete(get(id));
    }
}
