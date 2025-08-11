# InterviewLog Backend - MVP

This is a minimal Spring Boot backend for the **Interview Question Tracker** MVP.

## Features (MVP)
- User registration & login (JWT)
- Create / Read / Update / Delete interview questions
- Questions can be marked private or public
- Simple public feed and user-specific endpoints

## Tech
- Java 17, Spring Boot (Web + Data JPA)
- PostgreSQL
- Maven build

## Run Locally (quick)
1. Ensure Java 17+ and Maven are installed.
2. Start a PostgreSQL database on `localhost:5432` with database `interviewlog`.
   Example (postgres user `postgres` with password `postgres`):
   - Create DB: `createdb -U postgres interviewlog`
3. Update `src/main/resources/application.properties` if your DB credentials differ.
4. Build and run:
   ```bash
   mvn clean package
   mvn spring-boot:run
   ```
5. The server runs on `http://localhost:8080`

## API Endpoints (basic)
- `POST /api/auth/register`  -> body: `{ "email","password","name" }`
- `POST /api/auth/login`     -> body: `{ "email","password" }`
- `POST /api/questions`      -> create question (Auth required: `Authorization: Bearer <token>`)
- `GET  /api/questions/me`   -> list my questions (Auth required)
- `GET  /api/questions/public` -> public feed
- `PUT  /api/questions/{id}` -> update (owner only)
- `DELETE /api/questions/{id}` -> delete (owner only)

## Notes & Next Steps
- This project uses a **simple JWT utility** (JwtUtil) for token creation and parsing.
- Authentication is handled manually in controllers for MVP simplicity — replace with Spring Security filters for production.
- Tags are currently stored as comma-separated strings. Later migrate to a normalized tags table.
- Add pagination, search, ElasticSearch, reminders (email or scheduled jobs), and rate-limiting.
- Replace the JWT secret and never commit production secrets.

## Files included
- `pom.xml` - Maven config
- `src/main/java/...` - application code
- `src/main/resources/application.properties` - DB and server config

## Packaging
A zip file of this project is available in the workspace.

