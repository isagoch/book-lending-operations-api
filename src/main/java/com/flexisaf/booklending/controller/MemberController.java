package com.flexisaf.booklending.controller;

import com.flexisaf.booklending.dto.request.MemberRequest;
import com.flexisaf.booklending.dto.response.BorrowRecordResponse;
import com.flexisaf.booklending.dto.response.MemberResponse;
import com.flexisaf.booklending.service.BorrowRecordService;
import com.flexisaf.booklending.service.MemberService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@Tag(name = "Members", description = "Library member operations")
public class MemberController {

    private final MemberService memberService;
    private final BorrowRecordService borrowRecordService;

    public MemberController(MemberService memberService, BorrowRecordService borrowRecordService) {
        this.memberService = memberService;
        this.borrowRecordService = borrowRecordService;
    }

    @PostMapping
    @Operation(summary = "Register a member")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Member registered"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "409", description = "Email or member number already exists")
    })
    public ResponseEntity<MemberResponse> registerMember(@Valid @RequestBody MemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.registerMember(request));
    }

    @GetMapping
    @Operation(summary = "List members")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Members returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameter")
    })
    public ResponseEntity<Page<MemberResponse>> getAllMembers(Pageable pageable) {
        return ResponseEntity.ok(memberService.getAllMembers(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a member by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Member found"),
            @ApiResponse(responseCode = "400", description = "Member ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Member not found")
    })
    public ResponseEntity<MemberResponse> getMemberById(
            @Parameter(description = "ID of the member") @PathVariable Long id) {
        return ResponseEntity.ok(memberService.getMemberById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a member")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Member updated"),
            @ApiResponse(responseCode = "400", description = "Request validation failed or member ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Member not found"),
            @ApiResponse(responseCode = "409", description = "Email or member number already exists")
    })
    public ResponseEntity<MemberResponse> updateMember(
            @Parameter(description = "ID of the member to update") @PathVariable Long id,
            @Valid @RequestBody MemberRequest request) {
        return ResponseEntity.ok(memberService.updateMember(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a member")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Member deleted"),
            @ApiResponse(responseCode = "400", description = "Member ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Member not found"),
            @ApiResponse(responseCode = "409", description = "Member has active borrowing records or borrowing history")
    })
    public ResponseEntity<Void> deleteMember(
            @Parameter(description = "ID of the member to delete") @PathVariable Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/borrow-records")
    @Operation(summary = "Get borrowing history for a member")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Borrowing history returned"),
            @ApiResponse(responseCode = "400", description = "Member ID is invalid"),
            @ApiResponse(responseCode = "404", description = "Member not found")
    })
    public ResponseEntity<List<BorrowRecordResponse>> getBorrowRecordsByMember(
            @Parameter(description = "ID of the member") @PathVariable Long id) {
        return ResponseEntity.ok(borrowRecordService.getRecordsByMember(id));
    }
}
