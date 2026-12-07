package com.flexisaf.booklending;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.flexisaf.booklending.entity.Book;
import com.flexisaf.booklending.entity.Member;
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
class ValidationIntegrationTest {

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
    void invalidBookRequestReturnsValidationErrorFields() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "author": "Test Author",
                                  "totalCopies": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/books"));
    }

    @Test
    void invalidMemberEmailReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Test Member",
                                  "email": "not-an-email",
                                  "memberNumber": "V-1"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateIsbnReturnsConflict() throws Exception {
        createBook("First Book", "isbn-duplicate", 2);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookRequest("Second Book", "isbn-duplicate", 1)))
                .andExpect(status().isConflict());
    }

    @Test
    void duplicateMemberEmailReturnsConflict() throws Exception {
        registerMember("First Member", "duplicate@example.com", "V-2");

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(memberRequest("Second Member", "duplicate@example.com", "V-3")))
                .andExpect(status().isConflict());
    }

    @Test
    void missingBookReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/books/999"));
    }

    @Test
    void deletingBookWithBorrowingHistoryReturnsConflict() throws Exception {
        Long bookId = createBook("Borrowed Book", "isbn-history", 1);
        Long memberId = registerMember("History Member", "history@example.com", "V-4");
        mockMvc.perform(post("/api/borrow-records/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bookId": %d,
                                  "memberId": %d
                                }
                                """.formatted(bookId, memberId)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/books/{id}", bookId))
                .andExpect(status().isConflict());
    }

    @Test
    void malformedJsonReturnsBadRequestWithErrorFields() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Malformed request body."))
                .andExpect(jsonPath("$.path").value("/api/books"));
    }

    private Long createBook(String title, String isbn, int totalCopies) throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookRequest(title, isbn, totalCopies)))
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
                        .content(memberRequest(fullName, email, memberNumber)))
                .andExpect(status().isCreated());

        return memberRepository.findAll().stream()
                .map(Member::getId)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow();
    }

    private String bookRequest(String title, String isbn, int totalCopies) {
        return """
                {
                  "title": "%s",
                  "author": "Validation Author",
                  "isbn": "%s",
                  "category": "Test",
                  "totalCopies": %d
                }
                """.formatted(title, isbn, totalCopies);
    }

    private String memberRequest(String fullName, String email, String memberNumber) {
        return """
                {
                  "fullName": "%s",
                  "email": "%s",
                  "memberNumber": "%s"
                }
                """.formatted(fullName, email, memberNumber);
    }
}
