package cit.backen.library.management.system.config.kafka;


import cit.backen.library.management.system.exceptions.messaging.InvalidEventException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class KafkaErrorHandlingConfig {

    @Bean
    DefaultErrorHandler KafkaErrorHandler(){
        DefaultErrorHandler handler = new DefaultErrorHandler(new FixedBackOff(1000L,2L));
        handler.addNotRetryableExceptions(
                InvalidEventException.class,
                JacksonException.class
        );
        return handler;
    }
}
