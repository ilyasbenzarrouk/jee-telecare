package fr.telecare.utilisateurs;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.Instant;

interface UserRepository extends JpaRepository<User, Long> {

}
