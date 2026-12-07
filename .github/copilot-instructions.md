# Project: Book Lending Operations API (FlexiSAF internship)
Stack: Java 21, Spring Boot 3.5, Spring Web, Spring Data JPA/Hibernate, PostgreSQL, Maven, Bean Validation (jakarta), JUnit 5, Mockito. No Lombok.
Base package: com.flexisaf.booklending
Layers: controller (thin, no logic), service (all business logic, @Transactional for borrow/return), repository (JpaRepository), entity, dto.request, dto.response, exception, config.
Rules: never expose entities in the API (use DTOs). Use enum BorrowStatus {BORROWED, RETURNED}. Never hardcode credentials; read DB settings from env vars DB_URL, DB_USERNAME, DB_PASSWORD. Keep code simple and beginner-readable, with short comments. Only create what is asked. Do not add dependencies unless asked.
Errors: ResourceNotFoundException -> 404, BusinessRuleException -> 409, validation -> 400, handled in a @RestControllerAdvice returning JSON {timestamp,status,error,message,path}.