package cit.backen.library.management.system.unit.tests.loan;


import cit.backen.library.management.system.book.repository.BookRepository;
import cit.backen.library.management.system.loan.facade.LoanFacade;
import cit.backen.library.management.system.loan.mapper.LoanMapper;
import cit.backen.library.management.system.loan.repository.LoanRepository;
import cit.backen.library.management.system.loan.service.LoanService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class LoanServiceTest {
    @Mock LoanFacade loanFacade;
    @Mock LoanMapper loanMapper;
    @Mock LoanRepository loanRepository;
    @Mock BookRepository bookRepository;
    @InjectMocks LoanService loanService;


}
