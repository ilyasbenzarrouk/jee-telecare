package fr.telecare.notification;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.*;

@Configuration
class MessagingConfiguration {
    static final String QUEUE = "telecare.notifications";
    @Bean Queue notifications() { return QueueBuilder.durable(QUEUE).build(); }
    @Bean Jackson2JsonMessageConverter jsonMessages() {
        // The receiving listener supplies its own concrete AlertEvent type.
        return new Jackson2JsonMessageConverter();
    }
}
