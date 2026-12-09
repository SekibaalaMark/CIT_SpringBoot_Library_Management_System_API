package cit.backen.library.management.system.config.kafka;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    NewTopic loanCreatedTopic() {
        return TopicBuilder.name("library.loan-created")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic loanCreatedDlt() {
        return TopicBuilder.name("library.loan-created.DLT").partitions(3).replicas(1).build();
    }
}
