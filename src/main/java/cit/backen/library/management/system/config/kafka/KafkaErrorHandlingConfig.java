package cit.backen.library.management.system.config.kafka;


import cit.backen.library.management.system.exceptions.messaging.InvalidEventException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class KafkaErrorHandlingConfig {

    @Bean
    DefaultErrorHandler KafkaErrorHandler(KafkaTemplate<String,String> kafkaTemplate){
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer,new FixedBackOff(1000L,2L));
        handler.addNotRetryableExceptions(
                InvalidEventException.class,
                JacksonException.class
        );
        return handler;
    }
}
