package fr.telecare.alertes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import java.util.concurrent.TimeUnit;
import org.slf4j.*;

@Service
class NotificationOutbox {
    private final PendingEmailRepository pending;
    private final RabbitTemplate rabbit;
    private static final Logger log = LoggerFactory.getLogger(NotificationOutbox.class);
    NotificationOutbox(PendingEmailRepository pending, RabbitTemplate rabbit) {
        this.pending = pending;
        this.rabbit = rabbit;
        rabbit.setMandatory(true);
    }
    // Joins the alert transaction: a rollback also removes the intent to publish.
    @EventListener
    @Transactional(propagation=org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void record(AlertEvent event) {
        var row = new PendingEmail();
        row.alertId = event.alertId();
        row.statut = event.statut();
        row.destinataire = event.destinataire();
        pending.save(row);
    }
    // Separate transaction/connection: only committed events are visible.
    @Scheduled(fixedDelay=400)
    public void publishCommitted() {
        for (PendingEmail row : pending.findTop30ByOrderByIdAsc()) {
            var event = new AlertEvent(row.alertId, row.statut, row.destinataire);
            var confirmation = new CorrelationData(event.eventId());
            try {
                rabbit.convertAndSend("", MessagingConfiguration.QUEUE, event, confirmation);
                if (!confirmation.getFuture().get(3, TimeUnit.SECONDS).isAck() || confirmation.getReturned() != null) return;
                pending.deleteById(row.id);
            } catch (Exception e) {
                log.warn("Événement {} conservé pour un nouvel essai : {}", event.eventId(), e.getMessage());
                return;
            }
        }
    }
}
