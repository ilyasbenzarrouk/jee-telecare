package fr.telecare.utilisateurs;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/users")
class UserController {
    private final UserService service;
    UserController(UserService service) { this.service = service; }

    @GetMapping List<User> list() { return service.list(); }
    @GetMapping("/{id}") User get(@PathVariable long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    synchronized User create(@Valid @RequestBody UserInput input) { return service.save(null, input); }
    @PutMapping("/{id}")
    synchronized User update(@PathVariable long id, @Valid @RequestBody UserInput input) { return service.save(id, input); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }
}
