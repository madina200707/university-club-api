# Contributions

Solo project — all code, schema, documentation and the request collection were written by **Madina Azykeyeva**.

| Area | Endpoints / files |
|---|---|
| Clubs | `GET /api/clubs`, `GET /api/clubs/{id}`, `POST /api/clubs`, `PUT /api/clubs/{id}`, `DELETE /api/clubs/{id}`, `GET /api/clubs/{id}/members` |
| Students | `GET /api/students`, `GET /api/students/{id}`, `POST /api/students`, `PUT /api/students/{id}`, `DELETE /api/students/{id}`, `GET /api/students/{id}/memberships` |
| Memberships | `POST /api/memberships`, `GET /api/memberships/{id}`, `PATCH /api/memberships/{id}`, `DELETE /api/memberships/{id}` |
| Events | `GET /api/clubs/{id}/events`, `POST /api/clubs/{id}/events`, `GET /api/events/{id}`, `PUT /api/events/{id}`, `DELETE /api/events/{id}`, `GET /api/events/upcoming` |
| Reports | `GET /api/clubs/{id}/stats`, `GET /api/reports/top-clubs` |
| Database | `schema.sql`, `data.sql` |
| Errors | `GlobalExceptionHandler`, custom exceptions |
| Testing | `requests/api.http`, `requests/UniversityClubs.postman_collection.json` |