package cit.backen.library.management.system;

import cit.backen.library.management.system.book.enums.Edition;
import cit.backen.library.management.system.book.enums.Status;
import cit.backen.library.management.system.book.model.Book;
import cit.backen.library.management.system.book.repository.BookRepository;
import cit.backen.library.management.system.exceptions.book.BookUnavailableException;
import cit.backen.library.management.system.loan.dto.LoanRequest;
import cit.backen.library.management.system.loan.facade.LoanFacade;
import cit.backen.library.management.system.loan.mapper.LoanMapper;
import cit.backen.library.management.system.loan.model.Loan;
import cit.backen.library.management.system.loan.repository.LoanRepository;
import cit.backen.library.management.system.loan.service.LoanService;
import cit.backen.library.management.system.member.model.Member;
import cit.backen.library.management.system.member.model.Role;
import cit.backen.library.management.system.messaging.LoanEventProducer;
import cit.backen.library.management.system.messaging.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoanFacadeTest {
    @Mock LoanMapper loanMapper;
    @Mock LoanRepository loanRepository;
    @Mock BookRepository bookRepository;
    @Mock LoanEventProducer loanEventProducer;
    @Mock OutboxRepository outboxRepository;
    @Mock JsonMapper jsonMapper;
    @InjectMocks LoanFacade loanFacade;

    @Test
    void RejectLoanForABookAlreadyOnLoan(){
        LoanRequest loanRequest = new LoanRequest(3L,1L,1L);
        Book book = new Book("12XC90","Clean Code",Edition.FIRST,"Uncle Bob",Status.LOANED);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.countActiveLoansByMemberId(1L, cit.backen.library.management.system.loan.enums.Status.ACTIVE))
                .thenReturn(0L);

        assertThatThrownBy(()-> loanFacade.addLoan(loanRequest))
                .isInstanceOf(BookUnavailableException.class);
        verify(bookRepository,never()).save(any());
        verify(loanRepository,never()).save(any());
        verify(outboxRepository,never()).save(any());
    }

}
