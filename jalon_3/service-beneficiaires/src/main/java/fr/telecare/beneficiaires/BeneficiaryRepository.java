package fr.telecare.beneficiaires;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.Instant;

interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

}
