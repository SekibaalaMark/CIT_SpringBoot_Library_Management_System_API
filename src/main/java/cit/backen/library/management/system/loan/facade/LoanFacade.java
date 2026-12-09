package cit.backen.library.management.system.loan.facade;


import cit.backen.library.management.system.api.response.ApiResponse;
import cit.backen.library.management.system.book.model.Book;
import cit.backen.library.management.system.book.repository.BookRepository;
import cit.backen.library.management.system.exceptions.book.BookNotFoundException;
import cit.backen.library.management.system.exceptions.book.BookUnavailableException;
import cit.backen.library.management.system.exceptions.loan.MemberHasThreeActiveLoansException;
import cit.backen.library.management.system.loan.dto.LoanRequest;
import cit.backen.library.management.system.loan.dto.LoanResponse;
import cit.backen.library.management.system.loan.enums.Status;
import cit.backen.library.management.system.loan.mapper.LoanMapper;
import cit.backen.library.management.system.loan.model.Loan;
import cit.backen.library.management.system.loan.repository.LoanRepository;
import cit.backen.library.management.system.messaging.*;
import cit.backen.library.management.system.page.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LoanFacade {
    private final LoanMapper loanMapper;
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final LoanEventProducer loanEventProducer;
    private final OutboxRepository outboxRepository;
    private final JsonMapper jsonMapper;


    @Transactional
    public ApiResponse<LoanResponse> addLoan(LoanRequest request){
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(()-> new BookNotFoundException("Id: "+request.getBookId()));

        Loan loan = loanMapper.loanRequestToModel(request);
        long numberOfActiveLoans = loanRepository.countActiveLoansByMemberId(request.getMemberId(), Status.ACTIVE);

        if(numberOfActiveLoans>=3){
            throw new MemberHasThreeActiveLoansException();
        }


        if(book.getStatus()!= cit.backen.library.management.system.book.enums.Status.AVAILABLE){
            throw new BookUnavailableException(request.getBookId());
        }
        book.setStatus(cit.backen.library.management.system.book.enums.Status.LOANED);
        bookRepository.save(book);


        Loan newLoan = loanRepository.save(loan);

        LoanCreatedEvent event = new LoanCreatedEvent(UUID.randomUUID(),"LOAN_CREATED",Instant.now(),
                new LoanCreatedData(newLoan.getId(), request.getMemberId(), request.getBookId(),newLoan.getDateDue())
        );
        String payload = jsonMapper.writeValueAsString(event);
        outboxRepository.save(new OutboxMessage("library.loan-created",String.valueOf(event.data().memberId()),payload));


        LoanResponse loanResponse = loanMapper.loanModelToResponse(newLoan);
        return new ApiResponse<>("SUCCESS","Loan Added Successfully",loanResponse);
    }


    public ApiResponse<PageResponse<LoanResponse>> getAllLoans(int page, int pageSize){
        int zeroBasedPage = Math.max(0,page-1);
        Pageable pageable = PageRequest.of(zeroBasedPage,pageSize, Sort.by("dateDue").ascending());
        Page<Loan> loansPage = loanRepository.findAll(pageable);

        List<LoanResponse> loanResponseList = loansPage.getContent()
                .stream()
                .map(loanMapper::loanModelToResponse)
                .toList();
        PageResponse<LoanResponse> pageResponse = new PageResponse<>(
                loanResponseList,
                page,
                pageSize,
                loansPage.getTotalElements(),
                loansPage.getTotalPages(),
                loansPage.isLast()
        );

        return new ApiResponse<>("SUCCESS","Page of Loans",pageResponse);
    }

}
