package fr.telecare.interventions;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
class Receipt {
    @Id String requestKey;
    @Column(nullable=false, length=64) String fingerprint;
    @Column(nullable=false) Long resourceId;
}
interface ReceiptRepository extends JpaRepository<Receipt,String> {}
