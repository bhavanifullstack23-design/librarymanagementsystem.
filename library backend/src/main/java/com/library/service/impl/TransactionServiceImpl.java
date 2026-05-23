package com.library.service.impl;

import com.library.dto.request.IssueRequest;
import com.library.dto.request.ReturnRequest;
import com.library.dto.response.TransactionResponse;
import com.library.entity.Book;
import com.library.entity.IssueTransaction;
import com.library.entity.Member;
import com.library.entity.TransactionStatus;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.TransactionMapper;
import com.library.repository.BookRepository;
import com.library.repository.IssueTransactionRepository;
import com.library.repository.MemberRepository;
import com.library.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TransactionServiceImpl implements TransactionService {

    private static final int LOAN_PERIOD_DAYS = 14;

    private final IssueTransactionRepository transactionRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final TransactionMapper transactionMapper;

    /**
     * Issues a book to a member
     * Validation order:
     *  1. Member must exist and be ACTIVE
     *  2. Book must exist and not be deleted
     *  3. Book must have available copies
     *  4. Member must not already have this book issued (no active transaction for the pair)
     */
    @Override
    @Transactional
    public TransactionResponse issueBook(IssueRequest request) {
        Member member = findActiveMemberOrThrow(request.getMemberId());
        Book   book   = findActiveBookOrThrow(request.getBookId());

        validateBookAvailability(book);
        preventDuplicateIssue(book.getId(), member.getId());

        book.decreaseAvailableCopies();
        bookRepository.save(book);

        IssueTransaction transaction = IssueTransaction.builder()
                .book(book)
                .member(member)
                .issuedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(LOAN_PERIOD_DAYS))
                .status(TransactionStatus.ISSUED)
                .build();

        IssueTransaction saved = transactionRepository.save(transaction);

        log.info("Book issued: transactionId={}, bookId={}, memberId={}",
                saved.getId(), book.getId(), member.getId());

        return transactionMapper.toResponse(saved);
    }

    /**
     * Returns a previously issued book.
     *
     * Validation order:
     *  1. Transaction must exist
     *  2. Transaction status must be ISSUED or OVERDUE (not already returned)
     */
    @Override
    @Transactional
    public TransactionResponse returnBook(ReturnRequest request) {
        IssueTransaction transaction = findTransactionOrThrow(request.getTransactionId());

        if (!transaction.isActive()) {
            throw new BusinessRuleException(
                    "Transaction " + request.getTransactionId() + " is already returned");
        }

        transaction.markReturned();
        transaction.getBook().increaseAvailableCopies();

        bookRepository.save(transaction.getBook());
        IssueTransaction saved = transactionRepository.save(transaction);

        log.info("Book returned: transactionId={}, bookId={}, memberId={}",
                saved.getId(), saved.getBook().getId(), saved.getMember().getId());

        return transactionMapper.toResponse(saved);
    }

    @Override
    public List<TransactionResponse> getTransactionsByMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw ResourceNotFoundException.forMember(memberId);
        }
        return transactionRepository.findAllByMemberIdOrderByIssuedAtDesc(memberId)
                .stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    @Override
    public List<TransactionResponse> getTransactionsByBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw ResourceNotFoundException.forBook(bookId);
        }
        return transactionRepository.findAllByBookIdOrderByIssuedAtDesc(bookId)
                .stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    /**
     * Called by the daily scheduler to mark overdue transactions.
     */
    @Override
    @Transactional
    public void markOverdueTransactions() {
        List<IssueTransaction> overdueTransactions =
                transactionRepository.findOverdueTransactions(LocalDateTime.now());

        overdueTransactions.forEach(IssueTransaction::markOverdue);
        transactionRepository.saveAll(overdueTransactions);

        if (!overdueTransactions.isEmpty()) {
            log.info("Marked {} transactions as OVERDUE", overdueTransactions.size());
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private Member findActiveMemberOrThrow(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> ResourceNotFoundException.forMember(memberId));

        if (!member.isActive()) {
            throw new BusinessRuleException(
                    "Member " + memberId + " is INACTIVE and cannot issue books");
        }
        return member;
    }

    private Book findActiveBookOrThrow(Long bookId) {
        return bookRepository.findByIdAndDeletedFalse(bookId)
                .orElseThrow(() -> ResourceNotFoundException.forBook(bookId));
    }

    private void validateBookAvailability(Book book) {
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException(
                    "No copies available for book: '" + book.getTitle() + "'");
        }
    }

    private void preventDuplicateIssue(Long bookId, Long memberId) {
        boolean alreadyIssued =
                transactionRepository.existsActiveTransactionForBookAndMember(bookId, memberId);

        if (alreadyIssued) {
            throw new BusinessRuleException(
                    "Member already has an active issue for this book. Please return it before re-issuing.");
        }
    }

    private IssueTransaction findTransactionOrThrow(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forTransaction(id));
    }
}
