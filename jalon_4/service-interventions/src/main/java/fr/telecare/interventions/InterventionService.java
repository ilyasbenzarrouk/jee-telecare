package fr.telecare.interventions;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;
@Service
@Transactional
class InterventionService {
    private final InterventionRepository repo;
    private final Alertes alertes;
    private final Assistants assistants;
    private final Planning planning;
    private final Remote remote;
    private final Idempotency keys;

    InterventionService(InterventionRepository repo, Alertes alertes, Assistants assistants,
                        Planning planning, Remote remote, Idempotency keys) {
        this.repo = repo;
        this.alertes = alertes;
        this.assistants = assistants;
        this.planning = planning;
        this.remote = remote;
        this.keys = keys;
    }

    List<Intervention> list() { return repo.findAll(); }
    List<Intervention> forAlert(long id) { return repo.findByAlertId(id).stream().toList(); }
    Intervention get(long id) { return repo.findById(id).orElseThrow(() -> Errors.missing("Intervention")); }

    Intervention create(String key, InterventionInput input, boolean draft) {
        long id = keys.once(key, List.of(input, draft), () -> {
            if (repo.findByAlertId(input.alertId()).isPresent()) throw Errors.conflict("Alerte déjà réservée");
            validate(input);
            var i = new Intervention();
            i.alertId = input.alertId();
            i.assistantId = input.assistantId();
            i.statut = draft ? "BROUILLON" : "AFFECTEE";
            i.aSynchroniser = !draft;
            return repo.save(i).id;
        });
        return get(id);
    }

    Intervention update(long id, InterventionInput input) {
        var i = get(id);
        editable(i);
        validate(input);
        i.alertId = input.alertId();
        i.assistantId = input.assistantId();
        return i;
    }
    void delete(long id) {
        var i = get(id);
        editable(i);
        repo.delete(i);
    }
    private void editable(Intervention i) {
        if (!"BROUILLON".equals(i.statut)) throw Errors.conflict("Seul un brouillon est modifiable ou supprimable");
    }
    private void validate(InterventionInput input) {
        var a = remote.read("alertes", () -> alertes.get(input.alertId()));
        if (!"DECLENCHEE".equals(a.statut())) throw Errors.conflict("Alerte déjà prise en charge");
        var p = remote.read("alertes", () -> alertes.protocol(a.protocolId()));
        if (!p.type().equalsIgnoreCase(a.type())) throw Errors.invalid("Protocole incompatible");
        var u = remote.read("utilisateurs", () -> assistants.get(input.assistantId()));
        if (!u.actif() || !"ASSISTANT".equals(u.role())) throw Errors.invalid("Assistant actif requis");
        var shifts = remote.read("astreintes", () -> planning.available(a.dateDeclenchement().toString()));
        if (shifts.stream().noneMatch(s -> s.assistantId().equals(u.id())))
            throw Errors.invalid("Assistant hors astreinte à la date de déclenchement");
    }

    Intervention assign(long id) {
        var i = get(id);
        if ("BROUILLON".equals(i.statut)) {
            validate(new InterventionInput(i.alertId, i.assistantId));
            i.statut = "AFFECTEE";
            i.aSynchroniser = true;
        }
        return i;
    }
    Intervention arrive(long id, Instant at) {
        var i = get(id);
        if ("SUR_PLACE".equals(i.statut) && at.equals(i.heureArrivee)) return i;
        if (!"AFFECTEE".equals(i.statut)) throw Errors.conflict("Affectation préalable requise");
        var a = remote.read("alertes", () -> alertes.get(i.alertId));
        if (at.isBefore(a.dateDeclenchement())) throw Errors.invalid("Arrivée antérieure à l’alerte");
        i.heureArrivee = at;
        i.statut = "SUR_PLACE";
        return i;
    }
    Intervention close(long id, String report) {
        var i = get(id);
        if ("CLOTUREE".equals(i.statut) && report.equals(i.compteRendu)) return i;
        if (!"SUR_PLACE".equals(i.statut)) throw Errors.conflict("Arrivée préalable requise");
        i.compteRendu = report;
        i.statut = "CLOTUREE";
        i.aSynchroniser = true;
        return i;
    }

    List<Intervention> pending() { return repo.findByASynchroniserTrue(); }
    void acknowledged(long id, String status) {
        var i = get(id);
        if (status.equals(i.statut)) i.aSynchroniser = false;
    }
}
