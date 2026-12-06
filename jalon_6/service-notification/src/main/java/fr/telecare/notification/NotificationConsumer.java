package fr.telecare.notification;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.slf4j.*;

@Service
class NotificationConsumer {
    private final SentNoticeRepository sent;
    private final JavaMailSender smtp;
    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);
    NotificationConsumer(SentNoticeRepository sent, JavaMailSender smtp) {
        this.sent = sent;
        this.smtp = smtp;
    }
    @RabbitListener(queues=MessagingConfiguration.QUEUE, concurrency="1")
    @Transactional
    public void receive(AlertEvent e) {
        if (sent.existsById(e.eventId())) return;
        var mail = new SimpleMailMessage();
        mail.setFrom("permanence@telecare.example");
        mail.setTo(e.destinataire());
        mail.setSubject("Tele-Care | Alerte " + e.alertId() + " | " + e.statut());
        mail.setText("Bonjour, la permanence vous informe du nouveau statut de l’alerte "
            + e.alertId() + " : " + e.statut() + ".\nÉquipe de télé-assistance Maison Safran.");
        smtp.send(mail);
        var notice = new SentNotice();
        notice.eventId = e.eventId();
        notice.sentAt = Instant.now();
        sent.save(notice);
        log.info("Avis {} accepté par SMTP", e.eventId());
    }
}
