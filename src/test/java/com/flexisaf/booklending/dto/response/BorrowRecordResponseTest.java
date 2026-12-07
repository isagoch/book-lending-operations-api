package com.flexisaf.booklending.dto.response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.flexisaf.booklending.entity.Book;
import com.flexisaf.booklending.entity.BorrowRecord;
import com.flexisaf.booklending.entity.BorrowStatus;
import com.flexisaf.booklending.entity.Member;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BorrowRecordResponseTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 1, 20);

    @Test
    void borrowedRecordWithPastDueDateIsOverdue() {
        BorrowRecord record = createRecord(BorrowStatus.BORROWED, LocalDate.of(2026, 1, 10));

        BorrowRecordResponse response = BorrowRecordResponse.fromEntity(record, TODAY);

        assertTrue(response.isOverdue());
        assertEquals(10, response.getDaysOverdue());
    }

    @Test
    void borrowedRecordWithFutureDueDateIsNotOverdue() {
        BorrowRecord record = createRecord(BorrowStatus.BORROWED, LocalDate.of(2026, 1, 25));

        BorrowRecordResponse response = BorrowRecordResponse.fromEntity(record, TODAY);

        assertFalse(response.isOverdue());
        assertEquals(0, response.getDaysOverdue());
    }

    @Test
    void returnedRecordWithPastDueDateIsNotOverdue() {
        BorrowRecord record = createRecord(BorrowStatus.RETURNED, LocalDate.of(2026, 1, 10));

        BorrowRecordResponse response = BorrowRecordResponse.fromEntity(record, TODAY);

        assertFalse(response.isOverdue());
        assertEquals(0, response.getDaysOverdue());
    }

    private BorrowRecord createRecord(BorrowStatus status, LocalDate dueDate) {
        Book book = new Book(1L, "Title", "Author", "isbn-1", "Fiction", 3, 2, null, null);
        Member member = new Member(2L, "Alex Reader", "alex@example.com", "M-1", null, null);
        return new BorrowRecord(3L, book, member, dueDate.minusDays(14), dueDate, null,
                status, null, null);
    }
}
