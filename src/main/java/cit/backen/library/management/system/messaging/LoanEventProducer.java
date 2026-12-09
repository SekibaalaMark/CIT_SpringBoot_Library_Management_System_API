package cit.backen.library.management.system.messaging;


import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@RequiredArgsConstructor
@EnableScheduling
@Component
public class LoanEventProducer {


    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final OutboxRepository outboxRepository;


    public void loanCreated(LoanCreatedEvent event) {
        String payload = jsonMapper.writeValueAsString(event);//record -> Json Text
        kafkaTemplate.send("library.loan-created", String.valueOf(event.data().memberId()) ,payload);
    }

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void publishPending(){
        for(OutboxMessage message : outboxRepository.findTop100BySentAtIsNullOrderByCreatedAtAsc()){
            kafkaTemplate.send(message.getTopic(),message.getMessageKey(), message.getPayload()).join();
            message.markSent();
        }
    }
}