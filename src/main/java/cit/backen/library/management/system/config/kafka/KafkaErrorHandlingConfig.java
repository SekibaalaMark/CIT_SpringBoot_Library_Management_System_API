package cit.backen.library.management.system.config.kafka;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErrorHandlingConfig {

    @Bean
    DefaultErrorHandler KafkaErrorHandler(){
        return new DefaultErrorHandler(new FixedBackOff(1000L,2L));
    }
}
