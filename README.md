# Peer Tutoring Exchange (Spring Boot — Lab 02)

A Spring Boot REST API for a directory of peer tutors (`TutorProfile`) and their tutoring offers (`TutoringOffer`), backed by JPA and a relational database.

## Tech Stack
- Java 17+
- Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA, Jakarta Bean Validation)
- Relational Database:
  - **Default:** File-backed H2 (`jdbc:h2:file:./data/peertutoring`) so records persist across application restarts with zero external setup.
  - **PostgreSQL profile:** `application-postgres.properties` (`--spring.profiles.active=postgres` or `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` environment variables).

---

## Setup & Running the Application

### 1. Default (File-Backed H2)
```bash
./mvnw spring-boot:run
```
On Windows PowerShell:
```powershell
.\mvnw.cmd spring-boot:run
```
The server starts on `http://localhost:8080` and persists data to `./data/peertutoring.mv.db`.

### 2. PostgreSQL
Create a database named `peer_tutoring_exchange` (or override `DB_URL`), then run:
```bash
DB_URL=jdbc:postgresql://localhost:5432/peer_tutoring_exchange \
DB_USERNAME=postgres \
DB_PASSWORD=postgres \
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

---

## DTO Decisions & PATCH `null` Handling

- **Separate DTOs per operation** in `edu.sst.peertutoringexchange.dto`:
  - `TutorProfileCreateRequest`, `TutorProfileReplaceRequest`, `TutorProfilePatchRequest`, `TutorProfileResponse`
  - `TutoringOfferCreateRequest`, `TutoringOfferReplaceRequest`, `TutoringOfferPatchRequest`, `TutoringOfferResponse`
- **Entities never leave the service layer**: controllers accept request DTOs and return response DTOs. Generated `id` values are never accepted from clients and are always preserved on `PUT` and `PATCH`.
- **`PUT` (Replace)**: Requires the full editable state (`name`, `email`, `bio`, `tags` for profiles; `title`, `description`, `tags`, `ownerId` for listings). Missing or blank required fields return `400 Bad Request`.
- **`PATCH` (Partial Update) & Explicit `null` Handling**:
  - All fields in `*PatchRequest` are optional.
  - **Omitted fields or explicit `null` values are ignored** and preserve the existing persisted values in the database.
  - **Non-null blank strings** (e.g., `"bio": "   "`) are rejected with `400 Bad Request`.
- **Error Status Codes**:
  - `201 Created`: successful `POST`
  - `200 OK`: successful `GET`, `PUT`, `PATCH` (empty array `[]` when list/search has no matches)
  - `400 Bad Request`: invalid DTO input or blank search tag
  - `404 Not Found`: missing profile, missing listing, or unknown `ownerId`
  - `409 Conflict`: duplicate contact email (case-insensitive)

---

## API Endpoints

### Tutor Profiles (`/api/profiles`)
| Method | Path | Controller Method | Description |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | Create a tutor profile (`201`) |
| `GET` | `/api/profiles` | `findAll` | List all tutor profiles (`200`) |
| `GET` | `/api/profiles/{id}` | `findById` | Get a tutor profile by ID (`200` / `404`) |
| `PUT` | `/api/profiles/{id}` | `replace` | Replace full editable state (`200` / `404` / `409`) |
| `PATCH` | `/api/profiles/{id}` | `patch` | Partially update supplied fields (`200` / `404` / `409`) |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | Case-insensitive distinct tag search (`200`) |

### Tutoring Offers (`/api/listings`)
| Method | Path | Controller Method | Description |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | Create a tutoring offer for an existing owner (`201` / `404`) |
| `GET` | `/api/listings` | `findAll` | List all tutoring offers (`200`) |
| `GET` | `/api/listings/{id}` | `findById` | Get a tutoring offer by ID (`200` / `404`) |
| `PUT` | `/api/listings/{id}` | `replace` | Replace full editable state (`200` / `404`) |
| `PATCH` | `/api/listings/{id}` | `patch` | Partially update supplied fields (`200` / `404`) |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | Case-insensitive distinct tag search (`200`) |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | List offers owned by `ownerId` (`200` / `404`) |

---

## Sample Walkthrough (`curl`)

### 1. Create Tutor Profile (Asha Rao)
```bash
curl -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Asha Rao",
    "email": "asha@example.test",
    "bio": "Teaches Java to beginners",
    "tags": ["java"]
  }'
```

### 2. Create Tutoring Offer under Asha Rao
```bash
curl -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Java collections practice",
    "description": "Beginner exercises on lists and maps",
    "tags": ["collections"],
    "ownerId": 1
  }'
```

### 3. Search by Tag (Case-Insensitive) & Lookup by Owner
```bash
curl "http://localhost:8080/api/profiles/search?tag=JaVa"
curl "http://localhost:8080/api/listings/search?tag=COLLECTIONS"
curl "http://localhost:8080/api/listings/by-owner/1"
```

### 4. Partial Update (`PATCH`) Preserving Other Fields
```bash
curl -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{"bio": "Teaches Java and OOP to beginners", "name": null}'
```

---

## Postman Collection
Import [`postman_collection.json`](./postman_collection.json) into Postman to run all profile, listing, search, owner lookup, and error-case requests.

---

## Verification Results
- **Integration Tests (`./mvnw.cmd test`)**: `3/3` tests passed (`sampleWalkthroughCreateSearchAndLookupByOwner`, `profileCrudReplacePatchAndErrors`, `offerCrudReplacePatchAndOwnerErrors`), covering DTO responses, `201`/`200`/`400`/`404`/`409` status codes, mixed-case distinct tag search, empty-array searches, `PUT` replacement, `PATCH` with explicit `null`, duplicate email rejection, and unknown owner checks.
- **Restart Persistence Check**: Packaged the application and verified that `TutorProfile` and `TutoringOffer` records created before shutdown remained queryable via `GET /api/profiles` and `GET /api/listings/by-owner/{id}` after restarting the server against `./data/peertutoring`.
