# Java Library Management System

[![CI](https://github.com/getSafiq/java-library-management/actions/workflows/ci.yml/badge.svg)](https://github.com/getSafiq/java-library-management/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://adoptium.net/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.4-brightgreen.svg)](https://spring.io/projects/spring-boot)

A full-stack library management system built with Java 21, Spring Boot 3, Spring Security 6, Thymeleaf, and Spring Data JPA—offering public catalog search, member borrowing/returns, role-based librarian administration, a JSON catalog API, and a scheduled overdue notification engine with persistent audit logs.

---

## Why / Benefits

- **Server-rendered simplicity with enterprise security**: Combines Thymeleaf templates with Spring Security 6 CSRF protection, BCrypt passwords, and role-based access (`MEMBER`, `LIBRARIAN`, `ADMIN`) without heavy SPA build pipelines.
- **Automated overdue tracking**: A scheduled cron job (`OverdueNotificationService`) identifies past-due loans, marks them `OVERDUE`, logs notifications idempotently (never double-notifying), and can also be triggered on demand from the librarian dashboard.
- **Concurrency-safe copy counts**: Uses JPA `@Version` optimistic locking on `Book` entities so simultaneous checkouts never drive `availableCopies` negative.

## Use Cases

- **University & school libraries** managing student checkouts, catalog search, and overdue reminders.
- **Corporate or team knowledge libraries** tracking physical technical books and loan history.
- **Community & public libraries** needing a self-hosted, Docker-ready catalog and circulation portal.

## Who It's For

- **Organizations & librarians** looking for a lightweight, self-hosted circulation system.
- **Java & Spring developers** seeking a clean reference for Spring Boot 3 + Thymeleaf + Spring Security 6 RBAC + scheduled jobs.

## Features

- Public catalog search by title, author, ISBN, and category (Thymeleaf UI + `GET /api/v1/books` JSON API)
- Form-based authentication with BCrypt and role-aware navigation (`thymeleaf-extras-springsecurity6`)
- Member self-service borrowing, personal loan history (`/my-loans`), and returns
- Librarian book catalog creation (`/admin/books`) and overdue notification dashboard (`/admin/overdue`)
- Scheduled + on-demand overdue notification engine with persistent `NotificationLog` audit trail
- Out-of-the-box demo data seeder (`librarian`/`librarian123` and `member`/`member123`) configurable via env var

## Architecture

```mermaid
flowchart TD
    Browser[Web Browser] -->|Form Auth + CSRF| Sec[Spring Security 6]
    API[External Client] -->|GET /api/v1/books| ApiCtrl[LibraryApiController]
    Sec --> WebCtrl[LibraryWebController + Thymeleaf]
    WebCtrl --> LibSvc[LibraryService]
    ApiCtrl --> LibSvc
    Cron[Spring @Scheduled Cron] --> OverdueSvc[OverdueNotificationService]
    LibSvc & OverdueSvc --> JPA[(Spring Data JPA / PostgreSQL 16)]
```

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 3.4, Spring Web MVC, Thymeleaf, Spring Security 6, Spring Data JPA |
| Database | PostgreSQL 16 (Docker), H2 PostgreSQL mode (local default & tests) |
| Testing | JUnit 5, Spring Security Test (`@WithMockUser`), MockMvc, AssertJ |
| Formatting & CI | Spotless (Google Java Format), Maven Wrapper (`mvnw`), GitHub Actions |

## Quick Start

### Local

```bash
git clone https://github.com/getSafiq/java-library-management.git
cd java-library-management
./mvnw spring-boot:run
```

Open `http://localhost:8080/books`. Demo credentials (when `SEED_DEMO_DATA=true`):
- **Librarian**: `librarian` / `librarian123`
- **Member**: `member` / `member123`

### Docker Compose (App + PostgreSQL 16)

```bash
docker compose up --build
```

## Usage Examples / Routes

| Route | Role | Purpose |
| --- | --- | --- |
| `GET /books?q=&category=` | Public | Browse and search the catalog |
| `GET /api/v1/books?q=&category=` | Public | JSON catalog search endpoint |
| `POST /books/{id}/borrow` | Authenticated | Borrow an available copy |
| `GET /my-loans` | Authenticated | View active, overdue, and returned loans |
| `POST /loans/{id}/return` | Owner / Staff | Return a borrowed book |
| `GET /admin/books` & `POST /admin/books` | `LIBRARIAN` / `ADMIN` | Manage book inventory |
| `GET /admin/overdue` & `POST /admin/overdue/notify` | `LIBRARIAN` / `ADMIN` | View overdue loans & trigger reminder scan |

## Configuration

| Environment Variable | Default | Description |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | HTTP port |
| `DB_URL` | `jdbc:h2:mem:library;MODE=PostgreSQL;DB_CLOSE_DELAY=-1` | JDBC connection URL |
| `DB_USERNAME` / `DB_PASSWORD` | `sa` / *(empty)* | Database credentials |
| `DB_DRIVER` | `org.h2.Driver` | JDBC driver class |
| `DEFAULT_LOAN_DAYS` | `14` | Standard borrowing period in days |
| `OVERDUE_CHECK_CRON` | `0 0 8 * * *` | Cron schedule for automatic overdue notifications |
| `SEED_DEMO_DATA` | `true` | Seed demo accounts & sample books on startup |

## Testing

```bash
./mvnw spotless:check test
```

- `OverdueNotificationServiceTest`: Verifies past-due loan detection, `OVERDUE` status transition, notification persistence, and duplicate-send prevention.
- `LibraryWebIntegrationTest`: End-to-end MockMvc + Spring Security tests for catalog search, member RBAC restriction, librarian book creation, and member checkout.

## Project Structure

```text
src/
├── main/
│   ├── java/com/safiq/library/
│   │   ├── config/      # SecurityConfig, DataSeeder
│   │   ├── domain/      # Book, Member, Loan, NotificationLog
│   │   ├── repository/  # Spring Data JPA repositories
│   │   ├── service/     # LibraryService, OverdueNotificationService
│   │   └── web/         # LibraryWebController (Thymeleaf), LibraryApiController (REST)
│   └── resources/
│       ├── templates/   # catalog, login, my-loans, admin-books, admin-overdue
│       └── static/css/  # style.css
└── test/java/com/safiq/library/
    ├── service/         # OverdueNotificationServiceTest
    └── web/             # LibraryWebIntegrationTest
```

## Roadmap

- [ ] SMTP email sender adapter (`spring-boot-starter-mail`) for real email delivery
- [ ] Book reservation / waitlist queue when `availableCopies == 0`
- [ ] Late-fee calculation and payment tracking
- [ ] Member self-registration page

## Contributing

Contributions are warmly welcome! Whether you want to add an SMTP adapter, polish the Thymeleaf UI, or add new search filters, we'd love your help.

1. Review [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).
2. Check open [`good first issue`](https://github.com/getSafiq/java-library-management/labels/good%20first%20issue) tasks.
3. Fork, branch, run `./mvnw spotless:check test`, and open a Pull Request.

## License

MIT License — see [LICENSE](LICENSE).

## Author

**MD. Safiqul Islam Sumon**
- GitHub: [@getSafiq](https://github.com/getSafiq)
- LinkedIn: [linkedin.com/in/safiqul-islam-sumon](https://www.linkedin.com/in/safiqul-islam-sumon/)
