package com.flexisaf.booklending.controller;

import com.flexisaf.booklending.dto.request.BorrowRequest;
import com.flexisaf.booklending.dto.response.BorrowRecordResponse;
import com.flexisaf.booklending.service.BorrowRecordService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/borrow-records")
@Tag(name = "Borrow records", description = "Book borrowing and return operations")
public class BorrowRecordController {

    private final BorrowRecordService borrowRecordService;

    public BorrowRecordController(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    @PostMapping("/borrow")
    @Operation(summary = "Borrow a book")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book borrowed"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Book or member not found"),
            @ApiResponse(responseCode = "409", description = "No available copies or book already borrowed by this member")
    })
    public ResponseEntity<BorrowRecordResponse> borrowBook(@Valid @RequestBody BorrowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(borrowRecordService.borrowBook(request));
    }

    @PostMapping("/{id}/return")
    @Operation(summary = "Return a borrowed book")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book returned"),
            @ApiResponse(responseCode = "400", description = "Borrow record ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Borrow record not found"),
            @ApiResponse(responseCode = "409", description = "Book was already returned or available copies would exceed total copies")
    })
    public ResponseEntity<BorrowRecordResponse> returnBook(
            @Parameter(description = "ID of the borrow record") @PathVariable Long id) {
        return ResponseEntity.ok(borrowRecordService.returnBook(id));
    }

    @GetMapping
    @Operation(summary = "List borrow records")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Borrow records returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameter")
    })
    public ResponseEntity<Page<BorrowRecordResponse>> getAllBorrowRecords(Pageable pageable) {
        return ResponseEntity.ok(borrowRecordService.getAllBorrowRecords(pageable));
    }

    @GetMapping("/{id:[0-9]+}")
    @Operation(summary = "Get a borrow record by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Borrow record found"),
            @ApiResponse(responseCode = "400", description = "Borrow record ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Borrow record not found")
    })
    public ResponseEntity<BorrowRecordResponse> getBorrowRecordById(
            @Parameter(description = "ID of the borrow record") @PathVariable Long id) {
        return ResponseEntity.ok(borrowRecordService.getBorrowRecordById(id));
    }

    @GetMapping("/overdue")
    @Operation(summary = "List overdue borrow records")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Overdue borrow records returned")
    })
    public ResponseEntity<List<BorrowRecordResponse>> getOverdueRecords() {
        return ResponseEntity.ok(borrowRecordService.getOverdueRecords());
    }
}
