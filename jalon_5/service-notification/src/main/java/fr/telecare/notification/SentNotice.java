package fr.telecare.notification;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;

@Entity
class SentNotice {
    @Id String eventId;
    Instant sentAt;
}
interface SentNoticeRepository extends JpaRepository<SentNotice,String> {}
