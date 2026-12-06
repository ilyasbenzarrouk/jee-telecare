package fr.telecare.beneficiaires;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;

@Service
@Transactional
class ContactService {
    private final ContactRepository repo;
    private final BeneficiaryRepository beneficiaries;
    ContactService(ContactRepository repo, BeneficiaryRepository beneficiaries) {
        this.repo = repo;
        this.beneficiaries = beneficiaries;
    }
    List<Contact> list() { return repo.findAll(); }
    Contact get(long id) { return repo.findById(id).orElseThrow(() -> Errors.missing("Contact")); }
    Contact save(Long id, ContactInput input) {
        Contact entity = id == null ? new Contact() : get(id);
        if (!beneficiaries.existsById(input.beneficiaryId())) throw Errors.missing("Beneficiary");
        if (input.confiance() && repo.findByBeneficiaryIdOrderById(input.beneficiaryId()).stream()
                .anyMatch(c -> c.confiance && !c.id.equals(entity.id))) {
            throw Errors.conflict("Un contact de confiance existe déjà");
        }
        entity.trustedOwnerId = input.confiance() ? input.beneficiaryId() : null;
        entity.beneficiaryId = input.beneficiaryId();
        entity.nom = input.nom();
        entity.lien = input.lien();
        entity.telephone = input.telephone();
        entity.email = input.email();
        entity.confiance = input.confiance();
        return repo.save(entity);
    }
    void delete(long id) {

        repo.delete(get(id));
    }
    List<Contact> forBeneficiary(long id) { return repo.findByBeneficiaryIdOrderById(id); }
}
