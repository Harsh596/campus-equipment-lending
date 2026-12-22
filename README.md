# Campus Equipment Lending — Lab 02

Spring Boot REST API for **Campus Equipment Lending** managing lending desk profiles (`LendingDeskProfile`) and physical equipment listings (`EquipmentItem`) backed by PostgreSQL and Spring Data JPA.

- **Base Package**: `edu.sst.campusequipmentlending`
- **Entry Point**: `CampusEquipmentLendingApplication`
- **Postman Collection**: [`postman/CampusEquipmentLending_Lab02.postman_collection.json`](postman/CampusEquipmentLending_Lab02.postman_collection.json)

---

## Setup & Database Configuration

No database passwords or credentials are committed to git. `src/main/resources/application.properties` reads connection settings from environment variables:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/campus_equipment_lending}
spring.datasource.username=${DB_USERNAME:campus_lending_user}
spring.datasource.password=${DB_PASSWORD:}
```

### 1. Create the local PostgreSQL user and database

```sql
CREATE USER campus_lending_user WITH PASSWORD 'your_local_password';
CREATE DATABASE campus_equipment_lending OWNER campus_lending_user;
```

### 2. Run the application

```bash
export DB_URL="jdbc:postgresql://localhost:5432/campus_equipment_lending"
export DB_USERNAME="campus_lending_user"
export DB_PASSWORD="your_local_password"

./mvnw spring-boot:run
```

Alternatively, copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` (gitignored) and run with `--spring.profiles.active=local`.

---

## API Endpoints

### Lending Desk Profiles (`/api/profiles`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/profiles` | Create a lending desk profile | `201 Created`, `400 Bad Request`, `409 Conflict` (duplicate email) |
| `GET` | `/api/profiles` | List all profiles (`[]` if empty) | `200 OK` |
| `GET` | `/api/profiles/{id}` | Retrieve profile by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/profiles/{id}` | Full update (replace) profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/profiles/{id}` | Partial update profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/profiles/search?tag={tag}` | Case-insensitive exact tag search (`[]` if no match) | `200 OK`, `400 Bad Request` (blank tag) |

### Equipment Listings (`/api/listings`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/listings` | Create an equipment listing under an owner desk | `201 Created`, `400 Bad Request`, `404 Not Found` (unknown `ownerId`) |
| `GET` | `/api/listings` | List all listings (`[]` if empty) | `200 OK` |
| `GET` | `/api/listings/{id}` | Retrieve listing by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/listings/{id}` | Full update (replace) listing | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `PATCH` | `/api/listings/{id}` | Partial update listing | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `GET` | `/api/listings/search?tag={tag}` | Case-insensitive exact tag search (`[]` if no match) | `200 OK`, `400 Bad Request` (blank tag) |
| `GET` | `/api/listings/by-owner/{ownerId}` | List equipment owned by a desk (`[]` if owner exists with 0 listings) | `200 OK`, `404 Not Found` (unknown owner) |

---

## Endpoint Examples

### Create Lending Desk Profile
```json
POST /api/profiles
{
  "deskName": "Media Lab Lending Desk",
  "email": "media-desk@example.test",
  "equipmentSummary": "Camera and audio equipment",
  "categories": ["media"]
}
```

### Create Equipment Listing
```json
POST /api/listings
{
  "assetName": "Camera CAM-014",
  "description": "Mirrorless camera kit with battery and bag",
  "categories": ["camera"],
  "ownerId": 1
}
```

---

## DTO Design & Update Semantics

All DTOs live in `edu.sst.campusequipmentlending.dto`:
- `LendingDeskProfileCreateRequest`, `LendingDeskProfileReplaceRequest`, `LendingDeskProfilePatchRequest`, `LendingDeskProfileResponse`
- `EquipmentItemCreateRequest`, `EquipmentItemReplaceRequest`, `EquipmentItemPatchRequest`, `EquipmentItemResponse`

**Key Decisions**:
- **Entity Isolation**: Controllers accept only request DTOs and return only response DTOs. `id`, `createdAt`, and `updatedAt` are server-controlled. `EquipmentItemResponse` exposes bounded owner fields (`ownerId`, `ownerDeskName`) rather than a nested entity graph.
- **`PUT` (Full Replace)**: Requires all mandatory fields (`deskName`/`email`/`equipmentSummary` for profiles; `assetName`/`description`/`ownerId` for listings). Omitting `categories` replaces existing categories with `[]`. Preserves `id` and `createdAt`.
- **`PATCH` (Partial Update) & Explicit `null` Handling**:
  - **Omitted fields and explicit `null` values leave the existing stored values unchanged.**
  - Providing a non-null `categories` list replaces the stored tags; passing `[]` clears all tags.
  - Passing an empty/whitespace-only string for a required text field (`deskName`, `email`, `equipmentSummary`, `assetName`, `description`) returns `400 Bad Request`.
- **Category Tag Normalization**: Tags are trimmed, rejected with `400 Bad Request` if blank/null, deduplicated case-insensitively on write, and returned sorted in response DTOs.

---

## Verification Results

Verified end-to-end against local PostgreSQL 17 (`campus_equipment_lending`) with `spring-boot:run`:

- **Build & Test**: `./mvnw clean compile` (18 source files) and `./mvnw test` (`Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`) passed.
- **Empty Lists**: `GET /api/profiles` and `GET /api/listings` returned `200 OK` with `[]`.
- **Profiles (`/api/profiles`)**:
  - Created `Media Lab Lending Desk` (`media-desk@example.test`, `["media"]`) -> `201 Created`.
  - Duplicate mixed-case email (`MEDIA-DESK@EXAMPLE.TEST`) -> `409 Conflict`; invalid payload -> `400 Bad Request`.
  - `GET /api/profiles/{id}` -> `200 OK` (and `404 Not Found` for unknown ID `999999`).
  - `PUT /api/profiles/{id}` -> `200 OK` (replaced all editable fields while preserving `id` and `createdAt`; conflicting email -> `409 Conflict`).
  - `PATCH /api/profiles/{id}` -> `200 OK` (updated `equipmentSummary` while leaving explicit `deskName: null` and omitted `categories` unchanged).
  - `GET /api/profiles/search?tag=MeDiA` -> `200 OK` (1 match); `?tag=nonexistent` -> `200 OK` with `[]`; blank tag -> `400 Bad Request`.
- **Listings (`/api/listings`)**:
  - Created `Camera CAM-014` under `Media Lab Lending Desk` -> `201 Created`; unknown `ownerId` -> `404 Not Found`; invalid payload -> `400 Bad Request`.
  - `GET /api/listings/{id}` -> `200 OK` (and `404 Not Found` for unknown ID `999999`).
  - `PUT /api/listings/{id}` & `PATCH /api/listings/{id}` (explicit `null` and omitted fields preserved) -> `200 OK`.
  - `GET /api/listings/search?tag=CaMeRa` -> `200 OK` (1 match); `?tag=nonexistent` -> `200 OK` with `[]`.
  - `GET /api/listings/by-owner/{ownerId}` -> `200 OK` (1 match for owner `1`, `[]` for existing owner `2` with no listings, `404 Not Found` for unknown owner `999999`).
- **Restart Persistence**: Stopped and restarted the Spring Boot application, then re-fetched `/api/profiles/1` and `/api/listings/1`, confirming all changes survived the restart in PostgreSQL.
