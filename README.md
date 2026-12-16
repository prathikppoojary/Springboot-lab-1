# DevConnect Lab 01 - Group B

This project completes the Developer and Project modules in the Group B Spring Boot starter. It keeps the original package, JPA entities, PostgreSQL database, and layered structure.

## Requirements

- Java 17 or later
- Maven 3.9 or later
- PostgreSQL

## Database setup

Create the database and user used by the starter, or change the environment variables before starting the application. Run this as a PostgreSQL administrator, replacing the sample password with your own:

```sql
CREATE USER devconnect_b WITH PASSWORD 'your_password';
CREATE DATABASE devconnectB OWNER devconnect_b;
```

The application reads these environment variables:

- `DB_URL` (default: `jdbc:postgresql://localhost:5432/devconnectB`)
- `DB_USERNAME` (default: `devconnect_b`)
- `DB_PASSWORD` (default: empty)

Do not put database passwords in `application.properties` or commit them.

Hibernate uses `spring.jpa.hibernate.ddl-auto=update` to create/update the entity tables. The lab does not include a Skill controller, so add skills directly to the `skills` table before testing developer skill assignment. For example:

```sql
INSERT INTO skills (name, category) VALUES ('Java', 'Backend');
INSERT INTO skills (name, category) VALUES ('Spring Boot', 'Backend');
INSERT INTO skills (name, category) VALUES ('React', 'Frontend');
```

Use the generated `id` values from the `skills` table as `skillIds` in developer requests.

## Run

```bash
mvn spring-boot:run
```

## Developer endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/developers` | Create a developer |
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Get a developer |
| PUT | `/api/v1/developers/{id}` | Replace a developer |
| PATCH | `/api/v1/developers/{id}` | Partially update a developer |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill |

Create and PUT request fields:

| Field | Type | Meaning |
|---|---|---|
| `name` | string | Developer name; required |
| `email` | string | Unique email; required |
| `phoneNumber` | string | Unique phone number; required |
| `bio` | string | Bio; required |
| `city` | string | City |
| `skillIds` | array of numbers | IDs of existing Skill rows |
| `linkedInURL` | string | Optional unique LinkedIn URL |
| `githubInURL` | string | Optional unique GitHub URL |
| `yearsOfExperience` | number | Years of experience |

Developer responses contain `developerId`, the profile fields above, skill names, `createdAt`, and `updatedAt`. They do not expose JPA entities or nested project graphs.

Example create request:

```json
{
  "name": "Aarav Mehta",
  "email": "aarav@example.com",
  "phoneNumber": "9000000001",
  "bio": "Backend developer",
  "city": "Bengaluru",
  "skillIds": [1, 2],
  "linkedInURL": "https://www.linkedin.com/in/aarav-example",
  "githubInURL": "https://github.com/aarav-example",
  "yearsOfExperience": 2.0
}
```

## Project endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/projects` | Create a project |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Get a project |
| PUT | `/api/v1/projects/{id}` | Replace a project |
| PATCH | `/api/v1/projects/{id}` | Partially update a project |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by skill |
| GET | `/api/v1/projects/developer/{developerId}` | Get projects owned by or joined by a developer |

Project create and PUT request fields:

| Field | Type | Meaning |
|---|---|---|
| `title` | string | Project title; required |
| `description` | string | Project description; required |
| `ownerDeveloperId` | number | Existing developer ID; required |
| `status` | string | `OPEN`, `IN_PROGRESS`, `COMPLETED`, or `CANCELLED`; defaults to `OPEN` |

Example create request:

```json
{
  "title": "DevConnect API",
  "description": "Build the developer collaboration API",
  "ownerDeveloperId": 1,
  "status": "OPEN"
}
```

Project responses contain `projectId`, `title`, `description`, `status`, `ownerDeveloperId`, `ownerName`, `memberDeveloperIds`, `createdAt`, and `updatedAt`. Creating a project also creates an OWNER membership for its owner. Changing the owner updates the OWNER membership and retains the other project members.

Project skill search checks the skills of the project owner and its members. The starter's Project entity has no direct skills relationship, so the implementation uses the Developer-Skill and ProjectMember relationships already present in the model.

## PUT and PATCH behavior

- PUT replaces the editable fields in the request. Send the complete request body.
- PATCH changes only non-null fields in the request. A null or omitted value is treated as unchanged because the request DTO uses ordinary nullable Java fields.
- For a developer PATCH, `skillIds: []` clears the skill list. Omitting `skillIds` leaves it unchanged.
- For optional LinkedIn and GitHub URLs, send an empty string to clear the value. A null or omitted value leaves it unchanged in PATCH.
- IDs and creation timestamps are generated by the server and are never accepted from request DTOs.

## HTTP responses

- `200 OK`: successful GET, PUT, or PATCH.
- `201 Created`: successful POST.
- `400 Bad Request`: missing required values or unknown Skill IDs.
- `404 Not Found`: unknown developer, project, or project owner ID.
- `409 Conflict`: duplicate developer email, phone number, LinkedIn URL, or GitHub URL.

## Verification checklist

Use `API_CHECKLIST.md` to verify create, list, retrieve, PUT, PATCH, skill searches, project membership lookup, missing IDs, duplicate conflicts, and persistence after restarting the application.
