package fr.telecare.beneficiaires;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;

@Service
@Transactional
class BeneficiaryService {
    private final BeneficiaryRepository repo;
    private final ContactRepository contacts;
    BeneficiaryService(BeneficiaryRepository repo, ContactRepository contacts) {
        this.repo = repo;
        this.contacts = contacts;
    }
    List<Beneficiary> list() { return repo.findAll(); }
    Beneficiary get(long id) { return repo.findById(id).orElseThrow(() -> Errors.missing("Beneficiary")); }
    Beneficiary save(Long id, BeneficiaryInput input) {
        Beneficiary entity = id == null ? new Beneficiary() : get(id);

        entity.nom = input.nom();
        entity.age = input.age();
        entity.adresse = input.adresse();
        entity.pathologie = input.pathologie();
        entity.telephone = input.telephone();
        return repo.save(entity);
    }
    void delete(long id) {
        if (!contacts.findByBeneficiaryIdOrderById(id).isEmpty()) throw Errors.conflict("Supprimer les contacts en premier");
        repo.delete(get(id));
    }
}
