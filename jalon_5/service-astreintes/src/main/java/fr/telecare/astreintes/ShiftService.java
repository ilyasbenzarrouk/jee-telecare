package fr.telecare.astreintes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;

@Service
@Transactional
class ShiftService {
    private final ShiftRepository repo;

    ShiftService(ShiftRepository repo) {
        this.repo = repo;

    }
    List<Shift> list() { return repo.findAll(); }
    Shift get(long id) { return repo.findById(id).orElseThrow(() -> Errors.missing("Shift")); }
    Shift save(Long id, ShiftInput input) {
        Shift entity = id == null ? new Shift() : get(id);
        if (!input.fin().isAfter(input.debut())) throw Errors.invalid("La fin doit suivre le début");
        entity.assistantId = input.assistantId();
        entity.debut = input.debut();
        entity.fin = input.fin();
        return repo.save(entity);
    }
    void delete(long id) {

        repo.delete(get(id));
    }
    List<Shift> available(Instant at) { return repo.findByDebutLessThanEqualAndFinGreaterThan(at, at); }
}
