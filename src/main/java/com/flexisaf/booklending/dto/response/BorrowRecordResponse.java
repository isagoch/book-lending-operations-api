package com.flexisaf.booklending.dto.response;

import com.flexisaf.booklending.entity.BorrowRecord;
import com.flexisaf.booklending.entity.BorrowStatus;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BorrowRecordResponse {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private Long memberId;
    private String memberName;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BorrowStatus status;
    private boolean overdue;
    private long daysOverdue;

    public BorrowRecordResponse() {
    }

    public BorrowRecordResponse(Long id, Long bookId, String bookTitle, Long memberId, String memberName,
                                LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate,
                                BorrowStatus status, boolean overdue, long daysOverdue) {
        this.id = id;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.memberId = memberId;
        this.memberName = memberName;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.overdue = overdue;
        this.daysOverdue = daysOverdue;
    }

    public static BorrowRecordResponse fromEntity(BorrowRecord record) {
        return fromEntity(record, LocalDate.now());
    }

    public static BorrowRecordResponse fromEntity(BorrowRecord record, LocalDate today) {
        boolean overdue = record.getStatus() == BorrowStatus.BORROWED
                && record.getDueDate().isBefore(today);
        long daysOverdue = overdue
                ? ChronoUnit.DAYS.between(record.getDueDate(), today)
                : 0;

        return new BorrowRecordResponse(
                record.getId(),
                record.getBook().getId(),
                record.getBook().getTitle(),
                record.getMember().getId(),
                record.getMember().getFullName(),
                record.getBorrowDate(),
                record.getDueDate(),
                record.getReturnDate(),
                record.getStatus(),
                overdue,
                daysOverdue);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public BorrowStatus getStatus() {
        return status;
    }

    public void setStatus(BorrowStatus status) {
        this.status = status;
    }

    public boolean isOverdue() {
        return overdue;
    }

    public void setOverdue(boolean overdue) {
        this.overdue = overdue;
    }

    public long getDaysOverdue() {
        return daysOverdue;
    }

    public void setDaysOverdue(long daysOverdue) {
        this.daysOverdue = daysOverdue;
    }
}
