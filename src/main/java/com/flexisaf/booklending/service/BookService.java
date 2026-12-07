package com.flexisaf.booklending.service;

import com.flexisaf.booklending.dto.request.BookRequest;
import com.flexisaf.booklending.dto.response.BookResponse;
import com.flexisaf.booklending.entity.Book;
import com.flexisaf.booklending.exception.BusinessRuleException;
import com.flexisaf.booklending.exception.ResourceNotFoundException;
import com.flexisaf.booklending.repository.BookRepository;
import com.flexisaf.booklending.repository.BorrowRecordRepository;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public BookService(BookRepository bookRepository, BorrowRecordRepository borrowRecordRepository) {
        this.bookRepository = bookRepository;
        this.borrowRecordRepository = borrowRecordRepository;
    }

    public BookResponse createBook(BookRequest request) {
        String isbn = normalizeIsbn(request.getIsbn());
        if (isbn != null && bookRepository.existsByIsbn(isbn)) {
            throw new BusinessRuleException("A book with this ISBN already exists.");
        }

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(isbn);
        book.setCategory(request.getCategory());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getTotalCopies());
        return BookResponse.fromEntity(bookRepository.save(book));
    }

    public Page<BookResponse> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(BookResponse::fromEntity);
    }

    public BookResponse getBookById(Long id) {
        return BookResponse.fromEntity(findBookById(id));
    }

    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = findBookById(id);
        String isbn = normalizeIsbn(request.getIsbn());

        if (isbn != null) {
            bookRepository.findByIsbn(isbn)
                    .filter(existingBook -> !Objects.equals(existingBook.getId(), book.getId()))
                    .ifPresent(existingBook -> {
                        throw new BusinessRuleException("A book with this ISBN already exists.");
                    });
        }

        int borrowed = book.getTotalCopies() - book.getAvailableCopies();
        if (request.getTotalCopies() < borrowed) {
            throw new BusinessRuleException(
                    "Total copies cannot be less than the number of copies currently borrowed.");
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(isbn);
        book.setCategory(request.getCategory());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getTotalCopies() - borrowed);
        return BookResponse.fromEntity(bookRepository.save(book));
    }

    public void deleteBook(Long id) {
        Book book = findBookById(id);
        if (borrowRecordRepository.existsByBookId(id)) {
            throw new BusinessRuleException("Cannot delete a book that has borrowing history.");
        }
        bookRepository.delete(book);
    }

    public Page<BookResponse> searchBooks(String keyword, Pageable pageable) {
        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                        keyword, keyword, keyword, pageable)
                .map(BookResponse::fromEntity);
    }

    private Book findBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    private String normalizeIsbn(String isbn) {
        return isbn == null || isbn.isBlank() ? null : isbn;
    }
}
