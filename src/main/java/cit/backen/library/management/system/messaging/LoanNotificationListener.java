package cit.backen.library.management.system.messaging;

import cit.backen.library.management.system.exceptions.messaging.InvalidEventException;
import cit.backen.library.management.system.processed.events.model.ProcessedEvent;
import cit.backen.library.management.system.processed.events.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@RequiredArgsConstructor
@Component
public class LoanNotificationListener {

    private static final Logger log =
            LoggerFactory.getLogger(LoanNotificationListener.class);
    private final JsonMapper jsonMapper;
    private final ProcessedEventRepository processedEventRepository;

    @KafkaListener(topics = "library.loan-created", groupId = "notification-service")
    @Transactional
    public void onLoanCreated(String message) {
        LoanCreatedEvent event = jsonMapper.readValue(message, LoanCreatedEvent.class);
        if(processedEventRepository.existsById(event.eventId())){
            log.info("Duplicate Event {} skipped",event.eventId());
            return;
        }
        log.info("Loan {} is due {}",event.data().loanId(),event.data().dueDate());
        processedEventRepository.save(new ProcessedEvent(event.eventId()));
    }
}
