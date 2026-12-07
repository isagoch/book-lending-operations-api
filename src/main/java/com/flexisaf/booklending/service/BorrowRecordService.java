package com.flexisaf.booklending.service;

import com.flexisaf.booklending.dto.request.BorrowRequest;
import com.flexisaf.booklending.dto.response.BorrowRecordResponse;
import com.flexisaf.booklending.entity.Book;
import com.flexisaf.booklending.entity.BorrowRecord;
import com.flexisaf.booklending.entity.BorrowStatus;
import com.flexisaf.booklending.entity.Member;
import com.flexisaf.booklending.exception.BusinessRuleException;
import com.flexisaf.booklending.exception.ResourceNotFoundException;
import com.flexisaf.booklending.repository.BookRepository;
import com.flexisaf.booklending.repository.BorrowRecordRepository;
import com.flexisaf.booklending.repository.MemberRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BorrowRecordService {

    private static final int BORROW_PERIOD_DAYS = 14;

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public BorrowRecordService(
            BorrowRecordRepository borrowRecordRepository,
            BookRepository bookRepository,
            MemberRepository memberRepository) {
        this.borrowRecordRepository = borrowRecordRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public BorrowRecordResponse borrowBook(BorrowRequest request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Book not found with id: " + request.getBookId()));
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Member not found with id: " + request.getMemberId()));

        if (borrowRecordRepository.existsByMemberIdAndBookIdAndStatus(
                request.getMemberId(), request.getBookId(), BorrowStatus.BORROWED)) {
            throw new BusinessRuleException(
                    "This member has already borrowed this book and not returned it.");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("No available copies of this book.");
        }

        LocalDate borrowDate = LocalDate.now();
        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setBook(book);
        borrowRecord.setMember(member);
        borrowRecord.setBorrowDate(borrowDate);
        borrowRecord.setDueDate(borrowDate.plusDays(BORROW_PERIOD_DAYS));
        borrowRecord.setReturnDate(null);
        borrowRecord.setStatus(BorrowStatus.BORROWED);

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);
        BorrowRecord savedRecord = borrowRecordRepository.save(borrowRecord);

        return BorrowRecordResponse.fromEntity(savedRecord);
    }

    @Transactional
    public BorrowRecordResponse returnBook(Long recordId) {
        BorrowRecord record = borrowRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Borrow record not found with id: " + recordId));
        if (record.getStatus() == BorrowStatus.RETURNED) {
            throw new BusinessRuleException("This book has already been returned.");
        }

        record.setReturnDate(LocalDate.now());
        record.setStatus(BorrowStatus.RETURNED);

        Book book = record.getBook();
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new BusinessRuleException("Available copies cannot exceed total copies.");
        }
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        bookRepository.save(book);
        BorrowRecord savedRecord = borrowRecordRepository.save(record);
        return BorrowRecordResponse.fromEntity(savedRecord);
    }

    @Transactional(readOnly = true)
    public Page<BorrowRecordResponse> getAllBorrowRecords(Pageable pageable) {
        return borrowRecordRepository.findAll(pageable).map(BorrowRecordResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public BorrowRecordResponse getBorrowRecordById(Long id) {
        BorrowRecord record = borrowRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id: " + id));
        return BorrowRecordResponse.fromEntity(record);
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getOverdueRecords() {
        return getOverdueRecords(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getOverdueRecords(LocalDate today) {
        return borrowRecordRepository.findByStatusAndDueDateBefore(BorrowStatus.BORROWED, today)
                .stream()
                .map(record -> BorrowRecordResponse.fromEntity(record, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getRecordsByMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        return borrowRecordRepository.findByMemberId(memberId)
                .stream()
                .map(BorrowRecordResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getRecordsByBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResourceNotFoundException("Book not found with id: " + bookId);
        }
        return borrowRecordRepository.findByBookId(bookId)
                .stream()
                .map(BorrowRecordResponse::fromEntity)
                .toList();
    }
}
