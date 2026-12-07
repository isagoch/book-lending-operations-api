package com.flexisaf.booklending.controller;

import com.flexisaf.booklending.dto.request.BookRequest;
import com.flexisaf.booklending.dto.response.BorrowRecordResponse;
import com.flexisaf.booklending.dto.response.BookResponse;
import com.flexisaf.booklending.service.BorrowRecordService;
import com.flexisaf.booklending.service.BookService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Book catalog operations")
public class BookController {

    private final BookService bookService;
    private final BorrowRecordService borrowRecordService;

    public BookController(BookService bookService, BorrowRecordService borrowRecordService) {
        this.bookService = bookService;
        this.borrowRecordService = borrowRecordService;
    }

    @PostMapping
    @Operation(summary = "Create a book")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "409", description = "A book with this ISBN already exists")
    })
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.createBook(request));
    }

    @GetMapping
    @Operation(summary = "List books")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameter")
    })
    public ResponseEntity<Page<BookResponse>> getAllBooks(Pageable pageable) {
        return ResponseEntity.ok(bookService.getAllBooks(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a book by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found"),
            @ApiResponse(responseCode = "400", description = "Book ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    public ResponseEntity<BookResponse> getBookById(
            @Parameter(description = "ID of the book") @PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a book")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated"),
            @ApiResponse(responseCode = "400", description = "Request validation failed or book ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "409", description = "ISBN conflict or total copies below borrowed copies")
    })
    public ResponseEntity<BookResponse> updateBook(
            @Parameter(description = "ID of the book to update") @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.updateBook(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(responseCode = "400", description = "Book ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "409", description = "Book has borrowing history")
    })
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "ID of the book to delete") @PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search books")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching books returned"),
            @ApiResponse(responseCode = "400", description = "Invalid search or pagination parameter")
    })
    public ResponseEntity<Page<BookResponse>> searchBooks(
            @Parameter(description = "Search term matched against title, author, or category")
            @RequestParam String keyword,
            Pageable pageable) {
        return ResponseEntity.ok(bookService.searchBooks(keyword, pageable));
    }

    @GetMapping("/{id}/borrow-records")
    @Operation(summary = "Get borrowing history for a book")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Borrowing history returned"),
            @ApiResponse(responseCode = "400", description = "Book ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    public ResponseEntity<List<BorrowRecordResponse>> getBorrowRecordsByBook(
            @Parameter(description = "ID of the book") @PathVariable Long id) {
        return ResponseEntity.ok(borrowRecordService.getRecordsByBook(id));
    }
}
