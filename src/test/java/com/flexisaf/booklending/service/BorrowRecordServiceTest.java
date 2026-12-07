package com.flexisaf.booklending.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BorrowRecordServiceTest {

    @Mock
    private BorrowRecordRepository borrowRecordRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private BorrowRecordService borrowRecordService;

    @Test
    void borrowBookValidDecrementsCopiesAndSetsDatesAndStatus() {
        Book book = existingBook(3, 5);
        Member member = existingMember();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(member));
        when(borrowRecordRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, BorrowStatus.BORROWED))
                .thenReturn(false);
        when(bookRepository.save(book)).thenReturn(book);
        when(borrowRecordRepository.save(any(BorrowRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BorrowRecordResponse response = borrowRecordService.borrowBook(new BorrowRequest(1L, 2L));

        assertEquals(2, book.getAvailableCopies());
        assertEquals(BorrowStatus.BORROWED, response.getStatus());
        assertEquals(response.getBorrowDate().plusDays(14), response.getDueDate());
    }

    @Test
    void borrowBookWithNoCopiesThrowsAndDoesNotSave() {
        Book book = existingBook(0, 5);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(existingMember()));
        when(borrowRecordRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, BorrowStatus.BORROWED))
                .thenReturn(false);

        assertThrows(
                BusinessRuleException.class,
                () -> borrowRecordService.borrowBook(new BorrowRequest(1L, 2L)));

        verify(bookRepository, never()).save(any(Book.class));
        verify(borrowRecordRepository, never()).save(any(BorrowRecord.class));
    }

    @Test
    void borrowBookWithMissingBookThrowsResourceNotFoundException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> borrowRecordService.borrowBook(new BorrowRequest(1L, 2L)));
    }

    @Test
    void borrowBookWithMissingMemberThrowsResourceNotFoundException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(existingBook(3, 5)));
        when(memberRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> borrowRecordService.borrowBook(new BorrowRequest(1L, 2L)));
    }

    @Test
    void borrowBookWithDuplicateActiveBorrowThrowsBusinessRuleException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(existingBook(3, 5)));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(existingMember()));
        when(borrowRecordRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, BorrowStatus.BORROWED))
                .thenReturn(true);

        assertThrows(
                BusinessRuleException.class,
                () -> borrowRecordService.borrowBook(new BorrowRequest(1L, 2L)));
    }

    @Test
    void returnBookValidSetsReturnedStatusAndIncrementsCopies() {
        Book book = existingBook(1, 5);
        BorrowRecord record = existingRecord(book, existingMember(), BorrowStatus.BORROWED,
                LocalDate.now().minusDays(2));
        when(borrowRecordRepository.findById(3L)).thenReturn(Optional.of(record));
        when(bookRepository.save(book)).thenReturn(book);
        when(borrowRecordRepository.save(record)).thenReturn(record);

        BorrowRecordResponse response = borrowRecordService.returnBook(3L);

        assertEquals(BorrowStatus.RETURNED, response.getStatus());
        assertEquals(LocalDate.now(), response.getReturnDate());
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void returnBookSecondTimeThrowsAndLeavesCopiesUnchanged() {
        Book book = existingBook(2, 5);
        BorrowRecord record = existingRecord(book, existingMember(), BorrowStatus.RETURNED,
                LocalDate.now().minusDays(2));
        when(borrowRecordRepository.findById(3L)).thenReturn(Optional.of(record));

        assertThrows(BusinessRuleException.class, () -> borrowRecordService.returnBook(3L));

        assertEquals(2, book.getAvailableCopies());
        verify(bookRepository, never()).save(any(Book.class));
        verify(borrowRecordRepository, never()).save(any(BorrowRecord.class));
    }

    @Test
    void returnBookMissingRecordThrowsResourceNotFoundException() {
        when(borrowRecordRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> borrowRecordService.returnBook(3L));
    }

    @Test
    void getOverdueRecordsUsesProvidedDateForOverdueCalculation() {
        LocalDate today = LocalDate.of(2026, 1, 20);
        BorrowRecord overdueRecord = existingRecord(
                existingBook(1, 3), existingMember(), BorrowStatus.BORROWED, LocalDate.of(2026, 1, 10));
        when(borrowRecordRepository.findByStatusAndDueDateBefore(BorrowStatus.BORROWED, today))
                .thenReturn(List.of(overdueRecord));

        List<BorrowRecordResponse> responses = borrowRecordService.getOverdueRecords(today);

        assertEquals(1, responses.size());
        assertTrue(responses.get(0).isOverdue());
        assertEquals(10, responses.get(0).getDaysOverdue());
        assertNotNull(responses.get(0).getBookTitle());
        assertFalse(responses.get(0).getBookTitle().isBlank());
    }

    private Book existingBook(int availableCopies, int totalCopies) {
        return new Book(1L, "Title", "Author", null, "Fiction",
                totalCopies, availableCopies, null, null);
    }

    private Member existingMember() {
        return new Member(2L, "Alex Reader", "alex@example.com", "M-1", null, null);
    }

    private BorrowRecord existingRecord(Book book, Member member, BorrowStatus status, LocalDate dueDate) {
        return new BorrowRecord(3L, book, member, dueDate.minusDays(14), dueDate,
                null, status, null, null);
    }
}
