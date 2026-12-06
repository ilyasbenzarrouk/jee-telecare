package fr.telecare.beneficiaires;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.Instant;

interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByBeneficiaryIdOrderById(Long beneficiaryId);
}
