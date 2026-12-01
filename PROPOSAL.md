# Final Project Proposal — University Club Management API

**TEAM**
Members: Madina Azykeyeva (solo)

**ONE SENTENCE**
Our application lets a university manage student clubs, their members and their events.

**THE NOUNS (these become our tables)**
1. Club
2. Student
3. Membership
4. Event

**RELATIONSHIPS**
- One club has many memberships; one student has many memberships (students ↔ clubs is many-to-many through `memberships`).
- One club has many events.

**ENDPOINTS (24)**
```
GET    /api/clubs                       list clubs, filter ?category= &name=
GET    /api/clubs/{id}                  one club
POST   /api/clubs                       created club (201)
PUT    /api/clubs/{id}                  updated club
DELETE /api/clubs/{id}                  204
GET    /api/clubs/{id}/members          active members of the club
GET    /api/clubs/{id}/stats            statistics of the club
GET    /api/clubs/{id}/events           events of the club
POST   /api/clubs/{id}/events           created event (201)
GET    /api/students                    list students, ?search= &faculty=
GET    /api/students/{id}               one student
POST   /api/students                    created student (201)
PUT    /api/students/{id}               updated student
DELETE /api/students/{id}               204
GET    /api/students/{id}/memberships   memberships of the student
POST   /api/memberships                 student joins a club (201)
GET    /api/memberships/{id}            one membership
PATCH  /api/memberships/{id}            changed role
DELETE /api/memberships/{id}            student leaves the club (204)
GET    /api/events/upcoming             events between ?from= and ?to=
GET    /api/events/{id}                 one event
PUT    /api/events/{id}                 updated event
DELETE /api/events/{id}                 204
GET    /api/reports/top-clubs           clubs ranked by number of members
```

**THE BUSINESS RULE our server will refuse to break**
A student cannot join a club he/she is already an active member of, cannot join a club that is full (`maxMembers`), and a club cannot have two presidents at the same time.

**THREE ENDPOINTS THAT ARE NOT PLAIN CRUD**
1. `GET /api/clubs/{id}/stats` — members, free places, fill %, members per role, upcoming events
2. `GET /api/events/upcoming?from=&to=` — events of all clubs in a date range
3. `GET /api/reports/top-clubs?limit=` — clubs ranked by active members

**ONE THING WE WILL DELIBERATELY NOT BUILD**
Event registration / attendance (who comes to which event). Also no login and no frontend.

**WHO DOES WHAT**
Madina Azykeyeva — all parts of the project.