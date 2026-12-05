# Recipe API

A simple recipe-sharing REST API. Users register, log in with a JWT, publish recipes in categories
and comment on recipes. Authors manage only their own content; an administrator manages categories,
hides recipes, blocks users and sees statistics.

Backend only (no frontend).

## Technologies

- Java 21, Spring Boot 4.0.3, Maven (wrapper included)
- Spring Web MVC (REST), Bean Validation
- Spring Security + OAuth2 Resource Server (JWT, RS256), BCrypt password hashing
- Spring Data JPA, H2 in-memory relational database
- Springdoc OpenAPI (Swagger UI)
- JUnit 5, Mockito, MockMvc

## Architecture

```
controller  → binds HTTP (paths, query params, @Valid bodies) and delegates
service     → business rules + @Transactional, returns DTOs
repository  → Spring Data JPA (derived queries, Specifications for filtering)
model       → JPA entities
dto         → request/response records + DtoMapper
security    → JWT keys/tokens, password hashing, access rules, CORS, 401/403 bodies
exception   → global error handling (application/problem+json)
```

## Environment variables

Security configuration is not stored in the code or in `application.properties`:

| Variable | Meaning | Example |
|---|---|---|
| `ADMIN_EMAIL` | email of the first ADMIN, created at start-up | `admin@recipes.lt` |
| `ADMIN_PASSWORD` | password of that ADMIN | `choose-a-long-password` |
| `APP_CORS_ORIGIN` | browser origin allowed to call the API (optional) | `http://localhost:5173` |

There is no JWT secret to configure: the RSA signing key pair is generated in memory at every
start. Consequently tokens become invalid after a restart.

## Run the backend

Windows PowerShell:

```powershell
$env:ADMIN_EMAIL="admin@recipes.lt"; $env:ADMIN_PASSWORD="choose-a-long-password"
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
ADMIN_EMAIL=admin@recipes.lt ADMIN_PASSWORD=choose-a-long-password ./mvnw spring-boot:run
```

The API runs on http://localhost:8080. Swagger UI: http://localhost:8080/swagger-ui.html.
Example requests: `requests.http` (IntelliJ HTTP client).

## Run the frontend

There is no frontend in this project. CORS is already configured for a React dev server on
`http://localhost:5173`.

## Run the tests

```powershell
.\mvnw.cmd test
```

- `RecipeServiceTest`: service-layer unit test with Mockito mocks (no Spring, no database).
- `ApiIntegrationTest`: starts the whole application and calls it through HTTP (MockMvc).

## Demo accounts

- Administrator: the `ADMIN_EMAIL` / `ADMIN_PASSWORD` you start the app with
  (e.g. `admin@recipes.lt` / `choose-a-long-password`).
- User: register one with `POST /api/auth/register`, e.g. `user@recipes.lt` / `user-password-1`.

The database is in memory, so all data disappears when the application stops.

## Database structure

```
users        (id PK, name, email UNIQUE, password_hash, blocked)
user_roles   (user_id FK → users.id, role)                    roles: USER, ADMIN
categories   (id PK, name UNIQUE)
recipes      (id PK, title, description, status, created_at, updated_at,
              author_id FK → users.id, category_id FK → categories.id)
comments     (id PK, text, created_at, recipe_id FK → recipes.id, author_id FK → users.id)
```

Relationships:
- one user has many roles; one user writes many recipes and many comments;
- one recipe belongs to one author and one category;
- one recipe has many comments.

## Business rules

- Only the author or an ADMIN can edit / delete a recipe or a comment (otherwise 403).
- A blocked user can log in and read, but cannot create recipes or comments (403).
- A category that still has recipes cannot be deleted (409).
- Email and category names are unique (409).
- An ADMIN can hide a recipe (`HIDDEN`); hidden recipes are visible only to admins (404 for others).
- An ADMIN cannot be blocked (409).
- Registration always creates a `USER`; the client cannot choose a role.

## API endpoints

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | register (`name`, `email`, `password`) → 201 |
| POST | `/api/auth/login` | public | log in (`email`, `password`) → JWT |
| GET | `/api/auth/me` | logged in | current user |
| GET | `/api/categories` | public | all categories |
| POST | `/api/categories` | ADMIN | create category |
| PUT | `/api/categories/{id}` | ADMIN | rename category |
| DELETE | `/api/categories/{id}` | ADMIN | delete category (409 if it has recipes) |
| GET | `/api/recipes` | public | filtered, sorted, paged list |
| GET | `/api/recipes/mine` | logged in | my recipes |
| GET | `/api/recipes/{id}` | public | one recipe |
| POST | `/api/recipes` | logged in | create recipe |
| PUT | `/api/recipes/{id}` | author / ADMIN | edit recipe |
| DELETE | `/api/recipes/{id}` | author / ADMIN | delete recipe (and its comments) |
| PATCH | `/api/recipes/{id}/status` | ADMIN | `{"status":"HIDDEN"}` or `ACTIVE` |
| GET | `/api/recipes/{id}/comments` | public | comments of a recipe |
| POST | `/api/recipes/{id}/comments` | logged in | add comment |
| PUT | `/api/comments/{id}` | author / ADMIN | edit comment |
| DELETE | `/api/comments/{id}` | author / ADMIN | delete comment |
| GET | `/api/admin/users` | ADMIN | all users |
| PATCH | `/api/admin/users/{id}/blocked` | ADMIN | `{"blocked":true}` / `false` |
| GET | `/api/admin/stats` | ADMIN | counts of users, recipes, comments |

Send the token as `Authorization: Bearer <accessToken>`.

### Filtering, sorting and paging (`GET /api/recipes`)

| Parameter | Example | Meaning |
|---|---|---|
| `categoryId` | `3` | recipes of one category |
| `authorId` | `7` | recipes of one author |
| `q` | `soup` | text in title or description |
| `status` | `HIDDEN` | admins only (others always get `ACTIVE`) |
| `page` | `0` | zero-based page |
| `size` | `10` | 1–100 |
| `sort` | `createdAt,desc` | `id`, `title`, `createdAt`, `updatedAt` + `asc`/`desc` |

Response: `{"content":[...], "number":0, "size":10, "totalElements":1, "totalPages":1}`.

### Errors

Every error has the same `application/problem+json` body:
`type, title, status, detail, instance, fieldErrors`. Status codes: 400 invalid input,
401 no/invalid token, 403 not allowed, 404 not found, 409 conflict.
