package fr.telecare.alertes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Isolation;
import com.github.benmanes.caffeine.cache.*;
import java.time.Duration;

@Service
@Transactional
class AlertService {
    private final AlertRepository alerts;
    private final ProtocolRepository protocols;
    private final Dossiers dossiers;
    private final Terrain terrain;
    private final Assistants assistants;
    private final Remote remote;
    private final Idempotency keys;
    private final org.springframework.context.ApplicationEventPublisher events;
    AlertService(AlertRepository alerts, ProtocolRepository protocols, Dossiers dossiers,
                 Terrain terrain, Assistants assistants, Remote remote, Idempotency keys, org.springframework.context.ApplicationEventPublisher events) {
        this.alerts = alerts;
        this.protocols = protocols;
        this.dossiers = dossiers;
        this.terrain = terrain;
        this.assistants = assistants;
        this.remote = remote;
        this.keys = keys;
        this.events = events;
    }

    List<Alert> list() { return alerts.findAll(); }
    Alert get(long id) { return alerts.findById(id).orElseThrow(() -> Errors.missing("Alert")); }
    Protocol protocol(long id) { return protocols.findById(id).orElseThrow(() -> Errors.invalid("Protocole inconnu")); }
    List<InterventionView> interventions(long id) {
        return remote.read("interventions", () -> terrain.forAlert(id));
    }

    Alert create(String key, AlertInput input) {
        long id = keys.once(key, input, () -> {
            Alert a = new Alert();
            a.statut = "DECLENCHEE";
            apply(a, input);
            return alerts.save(a).id;
        });
        return get(id);
    }

    Alert update(long id, AlertInput input) {
        Alert a = get(id);
        editable(a);
        apply(a, input);
        invalidate(id);
        return a;
    }

    void delete(long id) {
        Alert a = get(id);
        editable(a);
        alerts.delete(a);
        invalidate(id);
    }

    private void editable(Alert a) {
        if (!a.statut.equals("DECLENCHEE") || !interventions(a.id).isEmpty())
            throw Errors.conflict("Une intervention lie déjà cette alerte");
    }

    private void apply(Alert a, AlertInput input) {
        Protocol p = protocol(input.protocolId());
        if (!p.type.equalsIgnoreCase(input.type())) throw Errors.invalid("Type incompatible avec le protocole");
        remote.read("beneficiaires", () -> dossiers.get(input.beneficiaryId()));
        List<ContactView> contacts = remote.read("beneficiaires", () -> dossiers.contacts(input.beneficiaryId()));
        ContactView trusted = contacts.stream().filter(ContactView::confiance).findFirst()
            .orElseThrow(() -> Errors.invalid("Contact de confiance manquant"));
        a.emailConfiance = trusted.email();
        a.beneficiaryId = input.beneficiaryId();
        a.protocolId = p.id;
        a.type = p.type;
        a.dateDeclenchement = input.dateDeclenchement();
        a.gravite = input.gravite();
    }

    record Detail(Alert alerte, BeneficiaryView beneficiaire, List<ContactView> contacts, Protocol protocole,
                  InterventionView intervention, UserView assistant) {}
    record Consultation(String source, Instant observeLe, Detail dossier) {}

    Consultation detail(long id) {
        Alert a = get(id);
        try {
            var beneficiary = remote.read("beneficiaires", () -> dossiers.get(a.beneficiaryId));
            var contacts = remote.read("beneficiaires", () -> dossiers.contacts(a.beneficiaryId));
            var intervention = interventions(id).stream().findFirst().orElse(null);
            UserView assistant = intervention == null ? null : remote.read("utilisateurs", () -> assistants.get(intervention.assistantId()));
            var value = new Consultation("DIRECT", Instant.now(), new Detail(a, beneficiary, contacts, protocol(a.protocolId), intervention, assistant));
            cache.put(id, value);
            return value;
        } catch (ResponseStatusException e) {
            var previous = cache.getIfPresent(id);
            if (e.getStatusCode().value() == 503 && previous != null)
                return new Consultation("CACHE", previous.observeLe(), previous.dossier());
            throw e;
        }
    }

    // Only a committed intervention authorizes a transition.
    Alert synchronize(long id, boolean requireClosure) {
        Alert a = get(id);
        var i = interventions(id).stream().findFirst().orElseThrow(() -> Errors.conflict("Intervention absente"));
        boolean closed = "CLOTUREE".equals(i.statut());
        if (requireClosure && !closed) throw Errors.conflict("Intervention encore ouverte");
        if ("BROUILLON".equals(i.statut())) throw Errors.conflict("Affectation en attente");
        if ("DECLENCHEE".equals(a.statut)) transition(a, "PRISE_EN_CHARGE");
        if (closed && !"RESOLUE".equals(a.statut)) {
            a.compteRendu = i.compteRendu();
            transition(a, "RESOLUE");
        }
        return a;
    }

    private void transition(Alert a, String status) {
        a.statut = status;
        invalidate(a.id);
        events.publishEvent(new AlertEvent(a.id, status, a.emailConfiance));
    }
    private final Cache<Long,Consultation> cache = Caffeine.newBuilder().maximumSize(500)
        .expireAfterWrite(Duration.ofMinutes(10)).build();
    private void invalidate(long id) { cache.invalidate(id); }
}
