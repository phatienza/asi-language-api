# Asi Language API — Architecture

## System Overview
REST API built with Spring Boot 4.x serving
Asi (Bantoanon) language vocabulary and lessons.

## Architecture Style
Layered architecture:
Controller → Service → Repository → Database

## Technology Decisions
- Java 21 — LTS version, modern features
- Spring Boot 4.x — auto-configuration, embedded Tomcat
- JPA/Hibernate — ORM, auto table generation
- H2 — in-memory DB for dev/test (zero setup)
- PostgreSQL — permanent storage for production
- Flyway — database migrations (Phase 1.6)
- SpringDoc — auto-generated Swagger UI

## API Design
- RESTful endpoints
- Base path: /api/v1/
- JSON responses
- Paginated list endpoints
- DTOs on all controller responses
  (never expose raw JPA entities)

## Deployment
- GitHub → GitHub Actions → Railway
- Profiles: dev / test / prod
- Environment variables for all secrets

## Future Considerations
- Dictionary layer (Phase 1.5)
- Audio file storage (Cloudinary/Supabase)
- Mobile app (React Native or Flutter)
- Community contributions portal