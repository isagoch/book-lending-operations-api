package com.flexisaf.booklending.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.flexisaf.booklending.dto.request.BookRequest;
import com.flexisaf.booklending.dto.response.BookResponse;
import com.flexisaf.booklending.entity.Book;
import com.flexisaf.booklending.exception.BusinessRuleException;
import com.flexisaf.booklending.exception.ResourceNotFoundException;
import com.flexisaf.booklending.repository.BookRepository;
import com.flexisaf.booklending.repository.BorrowRecordRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BorrowRecordRepository borrowRecordRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void createBookValidSetsAvailableCopiesToTotalCopies() {
        BookRequest request = new BookRequest("Title", "Author", "isbn-1", "Fiction", 4);
        when(bookRepository.existsByIsbn("isbn-1")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookResponse response = bookService.createBook(request);

        assertEquals(4, response.getTotalCopies());
        assertEquals(4, response.getAvailableCopies());
    }

    @Test
    void createBookDuplicateIsbnThrowsBusinessRuleException() {
        BookRequest request = new BookRequest("Title", "Author", "isbn-1", "Fiction", 4);
        when(bookRepository.existsByIsbn("isbn-1")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> bookService.createBook(request));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void getBookByIdMissingThrowsResourceNotFoundException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBookById(1L));
    }

    @Test
    void updateBookCannotReduceTotalCopiesBelowBorrowedCount() {
        Book book = existingBook();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        BookRequest request = new BookRequest("Title", "Author", null, "Fiction", 2);

        assertThrows(BusinessRuleException.class, () -> bookService.updateBook(1L, request));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void updateBookValidSetsAvailableCopiesAfterAccountingForBorrowedCopies() {
        Book book = existingBook();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        BookRequest request = new BookRequest("Updated title", "Author", null, "Fiction", 6);

        BookResponse response = bookService.updateBook(1L, request);

        assertEquals(6, response.getTotalCopies());
        assertEquals(3, response.getAvailableCopies());
    }

    @Test
    void deleteBookWithBorrowingHistoryThrowsAndDoesNotDelete() {
        Book book = existingBook();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowRecordRepository.existsByBookId(1L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> bookService.deleteBook(1L));

        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    void deleteBookWithoutBorrowingHistoryDeletesBook() {
        Book book = existingBook();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowRecordRepository.existsByBookId(1L)).thenReturn(false);

        bookService.deleteBook(1L);

        verify(bookRepository).delete(book);
    }

    private Book existingBook() {
        return new Book(1L, "Title", "Author", null, "Fiction", 5, 2, null, null);
    }
}
