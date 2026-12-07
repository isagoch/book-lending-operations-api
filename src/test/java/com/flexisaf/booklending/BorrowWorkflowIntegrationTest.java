package com.flexisaf.booklending;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.flexisaf.booklending.entity.Book;
import com.flexisaf.booklending.entity.BorrowRecord;
import com.flexisaf.booklending.repository.BookRepository;
import com.flexisaf.booklending.repository.BorrowRecordRepository;
import com.flexisaf.booklending.repository.MemberRepository;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BorrowWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @BeforeEach
    void cleanDatabase() {
        borrowRecordRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
    }

    @Test
    void borrowReturnAndHistoryWorkflow() throws Exception {
        Long bookId = createBook("Workflow Book", 2);
        Long memberId = registerMember("Workflow Member", "workflow@example.com", "WF-1");

        mockMvc.perform(post("/api/borrow-records/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(borrowRequest(bookId, memberId)))
                .andExpect(status().isCreated());

        BorrowRecord record = borrowRecordRepository.findAll().get(0);
        Long recordId = record.getId();

        mockMvc.perform(get("/api/books/{id}", bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(1));

        mockMvc.perform(post("/api/borrow-records/{id}/return", recordId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"));

        mockMvc.perform(get("/api/books/{id}", bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(2));

        mockMvc.perform(post("/api/borrow-records/{id}/return", recordId))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/members/{id}/borrow-records", memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(recordId))
                .andExpect(jsonPath("$[0].status").value("RETURNED"));
    }

    @Test
    void failedBorrowWithNoCopiesLeavesAvailableCopiesUnchanged() throws Exception {
        Long bookId = createBook("Limited Book", 1);
        Long firstMemberId = registerMember("First Member", "first@example.com", "WF-2");
        Long secondMemberId = registerMember("Second Member", "second@example.com", "WF-3");

        mockMvc.perform(post("/api/borrow-records/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(borrowRequest(bookId, firstMemberId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/books/{id}", bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(0));

        mockMvc.perform(post("/api/borrow-records/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(borrowRequest(bookId, secondMemberId)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/books/{id}", bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(0));
    }

    private Long createBook(String title, int totalCopies) throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "author": "Integration Author",
                                  "isbn": null,
                                  "category": "Test",
                                  "totalCopies": %d
                                }
                                """.formatted(title, totalCopies)))
                .andExpect(status().isCreated());

        return bookRepository.findAll().stream()
                .map(Book::getId)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow();
    }

    private Long registerMember(String fullName, String email, String memberNumber) throws Exception {
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "%s",
                                  "email": "%s",
                                  "memberNumber": "%s"
                                }
                                """.formatted(fullName, email, memberNumber)))
                .andExpect(status().isCreated());

        return memberRepository.findByEmail(email)
                .map(member -> member.getId())
                .orElseThrow();
    }

    private String borrowRequest(Long bookId, Long memberId) {
        return """
                {
                  "bookId": %d,
                  "memberId": %d
                }
                """.formatted(bookId, memberId);
    }
}
