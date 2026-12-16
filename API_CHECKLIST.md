# API verification checklist

Base URL: `http://localhost:8080`

## 1. Developer

- [ ] Create a developer with `POST /api/v1/developers` and existing `skillIds`.
- [ ] List developers with `GET /api/v1/developers`.
- [ ] Retrieve the created developer with `GET /api/v1/developers/{id}`.
- [ ] Replace all editable fields with `PUT /api/v1/developers/{id}`.
- [ ] Patch one field with `PATCH /api/v1/developers/{id}` and confirm other fields remain unchanged.
- [ ] Patch with `"skillIds": []` and confirm the skill list is cleared.
- [ ] Search a matching skill with `GET /api/v1/developers/search?skill=Java`.
- [ ] Search a nonmatching skill and confirm the result is an empty list.
- [ ] Request an unknown ID and confirm `404 Not Found`.
- [ ] Create a duplicate email or phone number and confirm `409 Conflict`.
- [ ] Use an unknown Skill ID and confirm `400 Bad Request`.

## 2. Project

- [ ] Create a project with `POST /api/v1/projects` and an existing `ownerDeveloperId`.
- [ ] List projects with `GET /api/v1/projects`.
- [ ] Retrieve the created project with `GET /api/v1/projects/{id}`.
- [ ] Replace project fields with `PUT /api/v1/projects/{id}`.
- [ ] Patch one field with `PATCH /api/v1/projects/{id}` and confirm other fields remain unchanged.
- [ ] Search projects by a skill held by the owner with `GET /api/v1/projects/search?skill=Java`.
- [ ] Search projects by a skill held by a project member.
- [ ] Retrieve projects owned by or joined by a developer with `GET /api/v1/projects/developer/{developerId}`.
- [ ] Request an unknown project or developer ID and confirm `404 Not Found`.

## 3. Persistence and response shape

- [ ] Restart the application and confirm created/updated records remain in PostgreSQL.
- [ ] Confirm response bodies contain DTO fields only, without recursive JPA relationships.
- [ ] Confirm generated IDs and creation timestamps are not accepted from request bodies.
