# Book Lending Operations API

REST API for managing school library book lending (FlexiSAF internship project).
Built with Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Maven.

## Problem
Manual library records lose track of borrowed books, overdue items and inventory.
This API centralises books, members, borrowing and returns, and enforces lending rules.

## Features
Book CRUD and search, member CRUD, borrow and return with automatic inventory updates,
borrowing history per member and per book, overdue tracking, validation, global error handling.

## Architecture
Controller → Service → Repository → PostgreSQL. DTOs for requests/responses; entities are never exposed.

## Database design
Tables: `books`, `members`, `borrow_records`. See the [Entity Relationship Diagram](docs/ERD.md)..
- One member has many borrow records (`borrow_records.member_id` → `members.id`).
- One book has many borrow records (`borrow_records.book_id` → `books.id`).
- `borrow_records` links books and members. Overdue is calculated (status BORROWED and due date before today), not stored.

## Setup
Requirements: JDK 21+, Maven, PostgreSQL.
1. Create the database: `CREATE DATABASE book_lending_db;`
2. Set environment variables (PowerShell):
   `setx DB_URL "jdbc:postgresql://localhost:5432/book_lending_db"`
   `setx DB_USERNAME "your_username"`
   `setx DB_PASSWORD "your_password"`
   Restart the terminal afterwards.
3. Run: `mvn spring-boot:run` (API on http://localhost:8081)
4. Tests: `mvn test` (needs a second database `book_lending_test_db`; see `src/test/resources/application-test.properties`)

## API docs
Swagger UI: http://localhost:8081/swagger-ui/index.html
OpenAPI JSON: http://localhost:8081/v3/api-docs

## Endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/books | Create book |
| GET | /api/books | List books |
| GET | /api/books/{id} | Get book |
| PUT | /api/books/{id} | Update book |
| DELETE | /api/books/{id} | Delete book |
| GET | /api/books/search?keyword=java | Search |
| GET | /api/books/{id}/borrow-records | Book history |
| POST | /api/members | Register member |
| GET | /api/members | List members |
| GET | /api/members/{id} | Get member |
| PUT | /api/members/{id} | Update member |
| DELETE | /api/members/{id} | Delete member |
| GET | /api/members/{id}/borrow-records | Member history |
| POST | /api/borrow-records/borrow | Borrow `{ "bookId": 1, "memberId": 1 }` |
| POST | /api/borrow-records/{id}/return | Return |
| GET | /api/borrow-records | All records |
| GET | /api/borrow-records/{id} | One record |
| GET | /api/borrow-records/overdue | Overdue records |

Sample book: `{ "title": "Introduction to Java Programming", "author": "John Smith", "isbn": "9781234567890", "category": "Computer Science", "totalCopies": 5 }`
Sample member: `{ "fullName": "Alex Johnson", "email": "alex@example.com", "memberNumber": "LIB001" }`

Error codes: 400 validation, 404 not found, 409 business rule or duplicate, 500 unexpected.

## Testing
35 automated tests (unit with Mockito, integration with a separate test database), all passing.
Screenshots of successful and failed requests are in `/Screenshots`.

## Hosted API
Not hosted. Run locally using the instructions above.

## Presentation
Link: [Presentation PDF](docs/presentation.pdf)

## Known limitations
No authentication, no deployment, no fines or reminders.

## Future improvements
Authentication and roles, fines, email reminders, reservations, borrowing limits.