package fr.telecare.alertes;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

@Entity
class PendingEmail {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    Long alertId;
    String statut;
    String destinataire;
}
interface PendingEmailRepository extends JpaRepository<PendingEmail,Long> {
    List<PendingEmail> findTop30ByOrderByIdAsc();
}
