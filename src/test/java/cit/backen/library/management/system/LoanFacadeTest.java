package cit.backen.library.management.system;

import cit.backen.library.management.system.book.enums.Edition;
import cit.backen.library.management.system.book.enums.Status;
import cit.backen.library.management.system.book.model.Book;
import cit.backen.library.management.system.book.repository.BookRepository;
import cit.backen.library.management.system.exceptions.book.BookNotFoundException;
import cit.backen.library.management.system.exceptions.book.BookUnavailableException;
import cit.backen.library.management.system.exceptions.loan.MemberHasThreeActiveLoansException;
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

    @Test
    void ASuccessfulBorrowsSavesExactlyOneLoan(){
        LoanRequest loanRequest = new LoanRequest(3L,1L,1L);
        Book book = new Book("12XC90","Clean Code",Edition.FIRST,"Uncle Bob",Status.AVAILABLE);
        Member member = new Member(
                "CM123456789012",  // 14 characters
                "Mark",            // 4–20 characters
                "Sekibaala",       // 4–20 characters
                "mark123",         // 4–50 characters
                "TestPass123!",    // At least 8 characters
                Role.MEMBER
        );

        Loan loan = new Loan(LocalDate.of(2026, 12, 26), cit.backen.library.management.system.loan.enums.Status.ACTIVE,member,book);


        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.countActiveLoansByMemberId(1L, cit.backen.library.management.system.loan.enums.Status.ACTIVE))
                .thenReturn(0L);
        when(loanMapper.loanRequestToModel(loanRequest)).thenReturn(loan);
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);
        when(loanMapper.loanModelToResponse(loan)).thenReturn(null);
        when(jsonMapper.writeValueAsString(any())).thenReturn("{}");
        loanFacade.addLoan(loanRequest);
        verify(loanRepository,times(1)).save(any(Loan.class));

    }

    @Test
    void BorrowingABookThatDoesNotExistThrowsNotFoundException(){
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        LoanRequest loanRequest = new LoanRequest(3L,1L,1L);
        assertThatThrownBy(()-> loanFacade.addLoan(loanRequest))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void AMemberWhoAlreadyHoldsThreeActiveLoansIsRejected(){
        LoanRequest loanRequest = new LoanRequest(3L,1L,1L);
        Book book = new Book("12XC90","Clean Code",Edition.FIRST,"Uncle Bob",Status.AVAILABLE);
        Member member = new Member("CM123456789012","Mark", "Sekibaala",
                "mark123", "TestPass123!", Role.MEMBER
        );

        when(bookRepository.findById(loanRequest.getBookId())).thenReturn(Optional.of(book));
        when(loanRepository.countActiveLoansByMemberId(loanRequest.getMemberId(), cit.backen.library.management.system.loan.enums.Status.ACTIVE))
                .thenReturn(3L);

        assertThatThrownBy(()-> loanFacade.addLoan(loanRequest))
                .isInstanceOf(MemberHasThreeActiveLoansException.class);

        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).save(any(Loan.class));
        verify(outboxRepository, never()).save(any());

    }



}
