# University Club Management API

A Spring Boot REST API that lets a university manage its **clubs**, the **students** who join them through **memberships**, and the **events** each club organises — with all data stored in PostgreSQL and every answer in JSON.

| | |
|---|---|
| Stack | Java 21, Spring Boot 3.3, Spring Data JPA, Bean Validation, PostgreSQL |
| Build | Maven (wrapper committed — no local Maven needed) |
| Structure | `controller` → `service` → `repository` (+ `entity`, `dto`, `exception`) |

---

## 1. Requirements

* JDK **21** (`java -version` must print 21)
* PostgreSQL **14+** running on `localhost:5432`

## 2. Create the database and load the schema

```bash
# 1) create an empty database
psql -U postgres -c "CREATE DATABASE university_clubs;"

# 2) load the schema and the demo data (optional — the application also does this itself on every start)
psql -U postgres -d university_clubs -f src/main/resources/schema.sql
psql -U postgres -d university_clubs -f src/main/resources/data.sql
```

Both SQL files are idempotent (`CREATE TABLE IF NOT EXISTS`, `ON CONFLICT DO NOTHING`), so running them again never duplicates anything. Hibernate does **not** create or change tables (`spring.jpa.hibernate.ddl-auto=none`): the schema lives only in the committed `schema.sql`.

## 3. Database credentials (not committed)

`application.properties` contains only placeholders. Give the application your password in **one** of two ways:

**a) a local file (easiest, also works in IntelliJ):**

```bash
cp local.properties.example local.properties
# then edit local.properties and set spring.datasource.password
```

`local.properties` is listed in `.gitignore`.

**b) environment variables:**

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/university_clubs` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | *(empty)* |

## 4. Start the application

```bash
./mvnw spring-boot:run
```

On Windows: `mvnw.cmd spring-boot:run`. The API listens on **http://localhost:8080**.

In IntelliJ IDEA: *File → Open* → select the project folder (it is imported as a Maven project) → run `UniversityClubsApplication`. The working directory must be the project folder so that `local.properties` is found (this is IntelliJ's default).

## 5. Data model

```
clubs 1 ──< memberships >── 1 students
clubs 1 ──< events
```

| Table | Purpose | Key columns |
|---|---|---|
| `clubs` | a student club | `name` (unique), `category`, `max_members` |
| `students` | a university student | `email` (unique), `student_number` (unique), `faculty`, `year_of_study` |
| `memberships` | a student belongs to a club | FK `student_id`, FK `club_id`, `role` (MEMBER / ORGANIZER / PRESIDENT), `status` (ACTIVE / LEFT) |
| `events` | an event organised by a club | FK `club_id`, `starts_at`, `ends_at`, `capacity` |

## 6. Business rules (enforced on the server)

All rules live in the **service** layer (`MembershipService`, `ClubService`, `EventService`), so no request — whichever endpoint it uses — can skip them. A broken rule returns **409 Conflict** with a message.

1. **A student cannot be an active member of the same club twice.**
2. **A club cannot have more active members than its `maxMembers`.** The club row is locked (`SELECT … FOR UPDATE`) while a student joins, so two simultaneous requests cannot both take the last place.
3. **A club can have only one active president** — both when joining and when changing a role.
4. **A membership that has ended cannot be changed or ended again** (sending the same `DELETE` twice → 409 the second time).
5. **`maxMembers` cannot be reduced below the current number of members.**

Rules 1 and 3 are additionally protected by partial unique indexes in `schema.sql`, so even a direct SQL insert cannot break them.
Validation (400): an event must start in the future, end after it starts and last at most 24 hours; e-mail must be valid; student number is 6–10 digits; etc.

## 7. Endpoints (24)

| # | Method | Path | What it does | Success |
|---|---|---|---|---|
| 1 | GET | `/api/clubs` | List clubs. Optional filters `?category=SPORTS` and `?name=part` | 200 |
| 2 | GET | `/api/clubs/{id}` | One club | 200 |
| 3 | POST | `/api/clubs` | Create a club | 201 |
| 4 | PUT | `/api/clubs/{id}` | Replace a club | 200 |
| 5 | DELETE | `/api/clubs/{id}` | Delete a club (its memberships and events too) | 204 |
| 6 | GET | `/api/clubs/{id}/members` | Active members of a club | 200 |
| 7 | GET | `/api/clubs/{id}/stats` | **Report:** members, free places, fill %, members per role, president, upcoming events | 200 |
| 8 | GET | `/api/clubs/{id}/events` | Events of a club | 200 |
| 9 | POST | `/api/clubs/{id}/events` | Create an event for a club | 201 |
| 10 | GET | `/api/students` | List students. Optional `?search=text` (name / e-mail) and `?faculty=Law` | 200 |
| 11 | GET | `/api/students/{id}` | One student | 200 |
| 12 | POST | `/api/students` | Create a student | 201 |
| 13 | PUT | `/api/students/{id}` | Replace a student | 200 |
| 14 | DELETE | `/api/students/{id}` | Delete a student (and his/her memberships) | 204 |
| 15 | GET | `/api/students/{id}/memberships` | All memberships of a student, active and past | 200 |
| 16 | POST | `/api/memberships` | A student joins a club (**rules 1–3**) | 201 |
| 17 | GET | `/api/memberships/{id}` | One membership | 200 |
| 18 | PATCH | `/api/memberships/{id}` | Change only the role (**rules 3–4**) | 200 |
| 19 | DELETE | `/api/memberships/{id}` | The student leaves the club (status → LEFT, history kept) (**rule 4**) | 204 |
| 20 | GET | `/api/events/upcoming` | **Filter:** events of all clubs between `?from=` and `?to=` (ISO date-time; default: next 30 days) | 200 |
| 21 | GET | `/api/events/{id}` | One event | 200 |
| 22 | PUT | `/api/events/{id}` | Replace an event | 200 |
| 23 | DELETE | `/api/events/{id}` | Delete an event | 204 |
| 24 | GET | `/api/reports/top-clubs` | **Report:** clubs ranked by active members, `?limit=1..50` (default 5) | 200 |

Full CRUD: clubs, students, events. Beyond CRUD: #1/#10 filters and search, #7 statistics, #20 date-range filter, #24 ranking.

### Status codes

| Code | When |
|---|---|
| 200 | successful read / update; **an empty result is `200 []`, never 404** |
| 201 | created (with a `Location` header) |
| 204 | deleted / left the club |
| 400 | invalid input — body lists every wrong field in `fieldErrors` |
| 404 | the id does not exist |
| 409 | a business rule or a uniqueness rule refuses the request |
| 500 | unexpected error — generic message only, **never a stack trace** |

## 8. Example requests (real output)

**1. Create a club**

```http
POST /api/clubs
Content-Type: application/json

{
  "name": "Volunteers United",
  "description": "Charity events and city clean-ups",
  "category": "VOLUNTEERING",
  "maxMembers": 40
}
```

Response — `201 Created`, header `Location: http://localhost:8080/api/clubs/12`

```json
{
    "id": 12,
    "name": "Volunteers United",
    "description": "Charity events and city clean-ups",
    "category": "VOLUNTEERING",
    "maxMembers": 40,
    "createdAt": "2026-12-02T02:16:38.0622227"
}
```

**2. Break a business rule — reduce `maxMembers` below the current number of members**

Robotics Club (id 1) has 4 active members, so its limit cannot be set to 2.

```http
PUT /api/clubs/1
Content-Type: application/json

{
  "name": "Robotics Club",
  "description": "Build robots",
  "category": "TECHNOLOGY",
  "maxMembers": 2
}
```

Response — `409 Conflict`

```json
{
    "timestamp": "2026-12-02T02:19:25.8078119",
    "status": 409,
    "error": "Conflict",
    "message": "Cannot set maxMembers to 2: the club already has 4 active members",
    "path": "/api/clubs/1"
}
```

More examples (400 validation errors, 404, all membership rules) are in the request collection — see section 9.

## 9. Request collection

Every endpoint (plus the error cases) is in:

* `requests/api.http` — IntelliJ IDEA HTTP Client: open the file, *Run All Requests in File*
* `requests/UniversityClubs.postman_collection.json` — Postman: *Import* → *Run collection*

Run them top to bottom on a fresh database: some requests save the id they created and later requests use it. The collection deletes what it created at the end, so it can be run again.

## 10. Project structure

```
src/main/java/edu/university/clubs
├── controller   HTTP only: paths, @Valid, status codes
├── service      business rules and transactions
├── repository   Spring Data JPA interfaces (queries)
├── entity       JPA entities mapped to the tables
├── dto          request / response records (entities are never returned directly)
└── exception    custom exceptions + GlobalExceptionHandler (one JSON error format)
src/main/resources
├── application.properties
├── schema.sql   tables, foreign keys, checks, unique indexes
└── data.sql     demo data
```

## 11. Deliberately NOT built

No user accounts / login, no event registration (RSVP) or attendance tracking, no frontend, no file uploads (club logos). See `PROPOSAL.md`.

## 12. Author

Solo project by **Madina Azykeyeva** — all endpoints, the database schema, validation, error handling and the request collection. Details: `CONTRIBUTIONS.md`.
