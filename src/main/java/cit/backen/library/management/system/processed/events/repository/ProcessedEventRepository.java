package cit.backen.library.management.system.processed.events.repository;

import cit.backen.library.management.system.processed.events.model.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEvent, UUID> {
}
