package cit.backen.library.management.system.integration.tests;

import cit.backen.library.management.system.book.enums.Edition;
import cit.backen.library.management.system.book.enums.Status;
import cit.backen.library.management.system.book.model.Book;
import cit.backen.library.management.system.book.repository.BookRepository;
import cit.backen.library.management.system.member.model.Member;
import cit.backen.library.management.system.member.model.Role;
import cit.backen.library.management.system.member.repository.MemberRepository;
import cit.backen.library.management.system.messaging.LoanEventProducer;
import cit.backen.library.management.system.messaging.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false"
})
@AutoConfigureMockMvc
@Testcontainers
public class LoanControllerIT {

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis = new GenericContainer<>("redis:7").withExposedPorts(6379);

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @MockitoBean
    LoanEventProducer loanEventProducer;      // replaces the real bean; no Kafka needed

    @Autowired
    MockMvc mockMvc;
    @Autowired
    BookRepository bookRepository;
    @Autowired
    OutboxRepository outboxRepository;
    @Autowired
    MemberRepository memberRepository;



    @Test
    void borrowingABookCreatesLoanAndOutboxEvent() throws Exception {
        // ARRANGE: the facade does bookRepository.findById, so the book must exist and be AVAILABLE
        Book book = bookRepository.save(new Book("12XC90","Clean Code", Edition.FIRST,"Uncle Bob", Status.AVAILABLE));
        Member member = memberRepository.save(new Member("CM123456789012","Mark", "Sekibaala",
                "mark123", "TestPass123!", Role.MEMBER
        ));

        // ACT + ASSERT (HTTP)
        mockMvc.perform(post("/api/v1/loans")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MEMBER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"period": 14, "member_id": %d, "book_id": %d}
                            """.formatted(member.getId(), book.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        // ASSERT (side effect): the event was queued in the outbox
        assertThat(outboxRepository.findAll())
                .anyMatch(m -> m.getTopic().equals("library.loan-created"));
    }
}