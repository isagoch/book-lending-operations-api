package com.flexisaf.booklending.repository;

import com.flexisaf.booklending.entity.BorrowRecord;
import com.flexisaf.booklending.entity.BorrowStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findByMemberId(Long memberId);

    List<BorrowRecord> findByBookId(Long bookId);

    boolean existsByMemberIdAndBookIdAndStatus(Long memberId, Long bookId, BorrowStatus status);

    boolean existsByBookId(Long bookId);

    boolean existsByMemberId(Long memberId);

    boolean existsByMemberIdAndStatus(Long memberId, BorrowStatus status);

    List<BorrowRecord> findByStatusAndDueDateBefore(BorrowStatus status, LocalDate date);
}
