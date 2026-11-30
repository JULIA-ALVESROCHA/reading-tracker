# Reading Tracker (Delivery 2: Full stack)

Semester assignment for Full Stack Web Development (UNIFAL-MG).
A web application that replaces a Word reading log with structured data: authors, books and readings (including the wishlist), with consistent input and validation.

Delivery 2 adds a **Spring Boot REST API** with an **H2 database stored in a file**. The Delivery 1 frontend (vanilla HTML, CSS and JavaScript) is served by Spring Boot and now reads and writes all data through the API. No application data is kept in `localStorage`.

Delivery 1 (frontend only) is tagged `delivery-1`.

**Video:** [demo and code walkthrough (Google Drive)](https://drive.google.com/drive/folders/1hO7J8IeGFdo4YnOPRJ8AOH90JosJXNds?usp=sharing)

## Team

| Name | Student ID |
| --- | --- |
| Julia Alves Rocha | 2025.1.08.015 |

## How to run

Requirements: **Java 21 or newer** (developed and tested with Java 21). Nothing else needs to be installed. The Maven wrapper downloads Maven and the dependencies on the first run.

1. Clone the repository.
   ```bash
   git clone https://github.com/JULIA-ALVESROCHA/reading-tracker.git
   cd reading-tracker
   ```
2. Start the application with one command.
   ```bash
   ./mvnw spring-boot:run        # macOS / Linux
   mvnw.cmd spring-boot:run      # Windows
   ```
3. Open http://localhost:8080.

On the first run the database is empty, so `src/main/resources/seed.json` is loaded into it. Later runs keep your changes and never load the seed again.

- **Reset data** (header button) deletes all data and loads the seed again. After a reset the records come back with new, higher IDs. This is expected: the database never reuses IDs.
- **To start over with IDs from 1:** stop the application, delete the `data/` folder, and start it again.
- **H2 console (optional):** http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:./data/readingtracker`, user `sa`, empty password.

Tested in Chrome (desktop and a 390 px phone viewport).

## Architecture

```
Browser (static/*.html + js)  --fetch /api/...-->  Controllers  -->  Services  -->  Repositories  -->  H2 (./data)
                                                    (HTTP only)      (rules)        (Spring Data JPA)
```

| Layer | Package | Responsibility |
| --- | --- | --- |
| Controllers | `controller` | Map HTTP methods and paths to service calls, set status codes (200, 201, 204). No business rules. |
| Services | `service` | All Section 4 rules, the status workflow, unique names, linked author check, cascade delete. Map entities to DTOs inside a transaction. |
| Repositories | `repository` | One `JpaRepository` per entity. Spring Data generates the SQL. |
| Entities | `model` | `Country`, `Theme`, `Author`, `Book`, `Reading` (`@Entity`). Book to Author and Book to Theme are many-to-many. |
| DTOs and mapper | `dto`, `mapper` | Request and response bodies use the `seed.json` shapes (`authorIds`, `themeIds`, `bookId`, `countryId`). Entities are never sent directly. |
| Errors | `exception` | `GlobalExceptionHandler` (`@RestControllerAdvice`) turns exceptions into the Section 7 error format. |
| Seed | `seed` | `SeedRunner` (`CommandLineRunner`) loads the seed only when the database is empty. `SeedService` is reused by `POST /api/reset`. |

### Persistence

- `spring.datasource.url=jdbc:h2:file:./data/readingtracker` stores the database in a file, so data survives a restart.
- `spring.jpa.hibernate.ddl-auto=update` creates the tables from the entities.
- `data/` is in `.gitignore`.
- The seed is read with Jackson 3 (`tools.jackson.databind`). Seed IDs are not copied: the database generates IDs, and a `Map` from each seed ID to the saved entity links books to authors and themes, and readings to books. Insert order: countries, themes, authors, books, readings.

### Frontend integration

Only `js/store.js` changed. Every function calls the API with `fetch` and relative URLs (`/api/books`), and throws an `ApiError` with the server's error body. The forms already show each `errors[]` message next to its field, as in Delivery 1.

## Project structure

```
reading-tracker/
├── pom.xml, mvnw, mvnw.cmd, .mvn/        Maven wrapper (one command to run)
└── src/main/
    ├── java/br/edu/unifal/readingtracker/
    │   ├── ReadingTrackerApplication.java
    │   ├── controller/   AuthorController, BookController, ReadingController,
    │   │                 ThemeController, CountryController, ResetController
    │   ├── service/      AuthorService, BookService, ReadingService, ThemeService,
    │   │                 CountryService, DomainRules (controlled values and shared checks)
    │   ├── repository/   one JpaRepository per entity
    │   ├── model/        Country, Theme, Author, Book, Reading
    │   ├── dto/          AuthorDto, BookDto, ReadingDto, ThemeDto, CountryDto,
    │   │                 ApiErrorDto, FieldErrorDto, SeedData
    │   ├── mapper/       DtoMapper (entity to DTO)
    │   ├── exception/    NotFound, Conflict, Validation exceptions and GlobalExceptionHandler
    │   └── seed/         SeedRunner, SeedService
    └── resources/
        ├── application.properties
        ├── seed.json
        └── static/       the Delivery 1 frontend
            ├── index.html, books.html, book.html, authors.html
            ├── css/style.css
            └── js/  store.js (API calls), validation.js, constants.js, strings.js,
                     ui.js, render.js, sort.js, forms/, pages/
```

## Pages

| Page | File | What it does |
| --- | --- | --- |
| Home / Reading log | `index.html` | Search, status chips, a shelf of recently read books, a summary banner, the full reading log (sortable by title, authors, status, year read and grade) and a Wishlist side panel with a quick "add to wishlist" box. |
| Books | `books.html` | All books as drawn covers, with search and sorting. Create a book (with an optional first reading). |
| Book | `book.html?id=…` | Cover, details, edit and delete the book, add / edit / delete its readings. |
| Authors | `authors.html` | Create, edit and delete authors. |

The covers are drawn with CSS (no images). Each book gets one of six colors from its ID. On phones the sidebar becomes a bottom bar, tables become cards, and the side panel moves below the log.

## REST API

All bodies are JSON with the same shapes as `seed.json`.

| Method | Path | Purpose | Success |
| --- | --- | --- | --- |
| GET | `/api/authors` | List authors | 200 |
| POST | `/api/authors` | Create an author | 201 |
| GET | `/api/authors/{id}` | Read one author | 200 |
| PUT | `/api/authors/{id}` | Update an author | 200 |
| DELETE | `/api/authors/{id}` | Delete an author (409 if linked to a book) | 204 |
| GET | `/api/books` | List books | 200 |
| POST | `/api/books` | Create a book | 201 |
| GET | `/api/books/{id}` | Read one book | 200 |
| PUT | `/api/books/{id}` | Update a book | 200 |
| DELETE | `/api/books/{id}` | Delete a book and its readings | 204 |
| GET | `/api/books/{id}/readings` | List a book's readings | 200 |
| POST | `/api/books/{id}/readings` | Add a reading to a book | 201 |
| GET | `/api/readings` | List all readings (reading log) | 200 |
| GET | `/api/readings/{id}` | Read one reading (extra) | 200 |
| PUT | `/api/readings/{id}` | Update a reading | 200 |
| DELETE | `/api/readings/{id}` | Delete a reading | 204 |
| GET | `/api/themes` | List themes | 200 |
| POST | `/api/themes` | Create a theme (409 if the name exists) | 201 |
| GET | `/api/countries` | List countries (fixed list) | 200 |
| POST | `/api/reset` | Delete all data and load the seed again | 204 |

Errors: **400** invalid data, **404** unknown ID, **409** duplicate author or theme name, or deleting an author linked to a book.

### Error format

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": [
    { "field": "yearRead", "message": "Year read is required when status is Read" },
    { "field": "grade", "message": "Grade must be between 0.0 and 10.0 in steps of 0.5" }
  ]
}
```

404 and 409 use the same format with an empty `errors` list:

```json
{ "status": 409, "message": "Author is linked to 1 book: O Alquimista", "errors": [] }
```

### Example: authors

`POST /api/authors`

```json
{ "name": "Clarice Lispector", "countryId": 3, "birthDate": "1920-12-10", "deathDate": "1977-12-09" }
```

Response `201 Created`

```json
{ "id": 102, "name": "Clarice Lispector", "countryId": 3, "birthDate": "1920-12-10", "deathDate": "1977-12-09" }
```

### Example: books

`PUT /api/books/57`

```json
{
  "title": "O Alquimista", "authorIds": [27], "publicationYear": 1988,
  "form": "Novel", "mode": "Prose", "content": "Fiction", "themeIds": [10, 11, 12, 26]
}
```

Response `200 OK`

```json
{
  "id": 57, "title": "O Alquimista", "authorIds": [27], "publicationYear": 1988,
  "form": "Novel", "mode": "Prose", "content": "Fiction", "themeIds": [10, 11, 12, 26]
}
```

### Example: readings

`POST /api/books/57/readings`

```json
{ "status": "Read", "yearRead": 2026, "grade": 8.5, "recommendedBy": null, "priority": null, "notes": "Second reading" }
```

Response `201 Created`

```json
{ "id": 144, "bookId": 57, "status": "Read", "yearRead": 2026, "grade": 8.5, "recommendedBy": null, "priority": null, "notes": "Second reading" }
```

An invalid reading, for example `{ "status": "Read", "grade": 7.3 }`, returns `400`:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": [
    { "field": "yearRead", "message": "Year read is required when status is Read" },
    { "field": "grade", "message": "Grade must be between 0.0 and 10.0 in steps of 0.5" }
  ]
}
```

IDs in the examples are the ones after a first run. After a reset they are higher. The frontend never hard-codes IDs.

## Requirement checklist

| ID | Requirement | Status | Notes |
| --- | --- | --- | --- |
| FR-01 | Manage authors | Implemented | Create, view, edit, delete through the API. Name unique ignoring case (409). Nationality from the fixed country list. Deleting a linked author returns 409 with a message naming the books, shown in a dialog. |
| FR-02 | Manage books | Implemented | Create, view, edit, delete. Authors and themes only from existing records (checked on the server). New themes created on the spot with `POST /api/themes`. |
| FR-03 | Manage readings | Implemented | Add, edit and delete readings. The new book form has an optional first reading section: one Save creates the book (`POST /api/books`) and its reading (`POST /api/books/{id}/readings`). Deleting a book deletes its readings on the server, after a confirmation that says how many. |
| FR-04 | Status workflow | Implemented | Want to read, Reading, Paused, Read, Abandoned. The server enforces the same rules as the form: year read required for Read, optional for Abandoned, empty otherwise; grade only for Read or Abandoned; priority only for Want to read. |
| FR-05 | Reading log | Implemented | Data from `GET /api/readings`. Every column sortable. Missing values show "-" and sort last. Default: year read (most recent first), then ID. |
| FR-06 | Validation | Implemented | Every Section 4 rule is checked in the form and again in the services. A rejected request returns 400 with field messages, shown next to each field. |
| FR-07 | Seed data and reset | Implemented | Seed loaded into H2 only when the database is empty. Data survives an application restart. Reset data calls `POST /api/reset`. |
| FR-08 | Filters and search | Partially implemented (optional) | In the frontend: search by title or author and status chips on the reading log; search on books and authors. |
| FR-09 | Wishlist | Implemented (optional) | Side panel with Want to read readings sorted by priority, showing who recommended each book. |
| FR-18 | DTOs and global error handling | Implemented (optional) | The API never exposes entities: DTO records and `DtoMapper`. All exceptions handled in `GlobalExceptionHandler` (`@RestControllerAdvice`). |

### Validation rules covered (FR-06)

- **Author:** name required and unique (ignoring case); nationality from the fixed list; birth date valid and not in the future; death date valid, not in the future, and after the birth date.
- **Book:** title required; authors only from existing records, no duplicates; publication year an integer, not 0, not in the future, negative for BC, and not later than any year read of its readings; form, mode and content from their lists; themes from existing records, no duplicates.
- **Reading:** book required; status required and from the list; year read required for Read, optional for Abandoned, empty otherwise, not in the future and not earlier than the publication year; grade only for Read or Abandoned, 0.0 to 10.0 in steps of 0.5; priority only for Want to read.

The same rules live in the services (`AuthorService`, `BookService`, `ReadingService`, `ThemeService` and `DomainRules`), with the same messages as `js/strings.js`.

## Libraries

Only the stack allowed in Section 3: Java 21, Spring Boot 4 (Spring Web, Spring Data JPA), H2 and its console module. No frontend frameworks or build tools. No extra libraries needed approval.

## AI usage

| Tool | Used for | Parts affected |
| --- | --- | --- |
| Claude (Anthropic) | Generated code from my instructions, explained it, and helped test it. Delivery 1: the frontend structure, forms, validation and styles. Delivery 2: the Spring Boot backend and the switch of the data layer to the API. I reviewed and tested all of it, and I can explain every part. | Delivery 1: `static/*.html`, `static/css/style.css`, `static/js/**`. Delivery 2: `src/main/java/**`, `application.properties`, `pom.xml`, `static/js/store.js`, this README. |
