package fr.telecare.utilisateurs;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;

@Service
@Transactional
class UserService {
    private final UserRepository repo;

    UserService(UserRepository repo) {
        this.repo = repo;

    }
    List<User> list() { return repo.findAll(); }
    User get(long id) { return repo.findById(id).orElseThrow(() -> Errors.missing("User")); }
    User save(Long id, UserInput input) {
        User entity = id == null ? new User() : get(id);

        entity.nom = input.nom();
        entity.email = input.email();
        entity.role = input.role();
        entity.actif = input.actif();
        return repo.save(entity);
    }
    void delete(long id) {

        repo.delete(get(id));
    }
}
