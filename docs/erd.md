# Entity Relationship Diagram

```mermaid
erDiagram
    MEMBERS ||--o{ BORROW_RECORDS : "has many"
    BOOKS ||--o{ BORROW_RECORDS : "has many"

    BOOKS {
        BIGINT id PK
        VARCHAR_255 title
        VARCHAR_255 author
        VARCHAR_20 isbn UK
        VARCHAR_100 category
        INTEGER total_copies
        INTEGER available_copies
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    MEMBERS {
        BIGINT id PK
        VARCHAR_255 full_name
        VARCHAR_255 email UK
        VARCHAR_50 member_number UK
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    BORROW_RECORDS {
        BIGINT id PK
        BIGINT book_id FK
        BIGINT member_id FK
        DATE borrow_date
        DATE due_date
        DATE return_date
        VARCHAR_20 status
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
```

## Relationship explanation

- **Member → Borrow records (one-to-many):** one member can have many borrow records. Each record belongs to exactly one member through `borrow_records.member_id`, a foreign key to `members.id`.
- **Book → Borrow records (one-to-many):** one book can appear in many borrow records. Each record belongs to exactly one book through `borrow_records.book_id`, a foreign key to `books.id`.
- **`borrow_records` is the link between books and members.** Together the two relationships form a many-to-many between books and members, with the borrow details (dates and status) stored on the link table.
- **Constraints:** `isbn`, `email` and `member_number` are unique. `return_date` is null until the book is returned. `status` is `BORROWED` or `RETURNED`.
- **Overdue is not stored.** It is calculated as status `BORROWED` with a due date before today.