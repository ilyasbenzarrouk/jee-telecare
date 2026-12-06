package fr.telecare.notification;

/** Identité métier stable, même après une nouvelle livraison AMQP. */
public record AlertEvent(Long alertId, String statut, String destinataire) {
    public String eventId() { return alertId + "-" + statut; }
}
