package fr.telecare.interventions;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;

@Service
@Transactional
class InterventionService {
    private final InterventionRepository repo;

    InterventionService(InterventionRepository repo) {
        this.repo = repo;

    }
    List<Intervention> list() { return repo.findAll(); }
    Intervention get(long id) { return repo.findById(id).orElseThrow(() -> Errors.missing("Intervention")); }
    Intervention save(Long id, InterventionInput input) {
        Intervention entity = id == null ? new Intervention() : get(id);
        if (entity.id == null) entity.statut = "BROUILLON";
        entity.alertId = input.alertId();
        entity.assistantId = input.assistantId();
        return repo.save(entity);
    }
    void delete(long id) {

        repo.delete(get(id));
    }
}
