# DevConnect API

## Overview
DevConnect is a Spring Boot REST API for managing developers, projects, and their relationships.

## Group
- Group: A
- Language: Java 17
- Framework: Spring Boot
- Database: PostgreSQL
- Build Tool: Maven

## Setup Instructions

1. Clone the repository:
   ```bash
   git clone https://github.com/arunima26vats/DevConnect.git
   cd DevConnect
   ```

2. Configure PostgreSQL credentials in `src/main/resources/application.properties`.

3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   On Windows:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

4. The API runs at:
   `http://localhost:8080`

## Developer Endpoints

Base path: `/api/v1/developers`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/` | Create developer |
| GET | `/` | List developers |
| GET | `/{id}` | Retrieve developer |
| PUT | `/{id}` | Replace developer |
| PATCH | `/{id}` | Partially update developer |
| GET | `/search?skill={skill}` | Search developers by skill |

## Project Endpoints

Base path: `/api/v1/projects`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/` | Create project |
| GET | `/` | List projects |
| GET | `/{id}` | Retrieve project |
| PUT | `/{id}` | Replace project |
| PATCH | `/{id}` | Partially update project |
| GET | `/search?skill={skill}` | Search projects by tech stack |
| GET | `/developers/{id}` | Retrieve projects by developer ID |

## Project DTO Fields

### Create / Update Request
- `projectTitle`: Project title
- `description`: Project description
- `githubUrl`: GitHub repository URL
- `ownerId`: Existing developer ID
- `techStack`: List of existing skill names

### Response
- `projectId`: Server-generated project ID
- `projectTitle`: Project title
- `description`: Project description
- `githubUrl`: GitHub URL
- `ownerId`: Owner's developer ID
- `techStack`: List of skill names
- `createdAt`: Server-generated creation timestamp

## API Behaviour
- Controllers use DTOs rather than exposing JPA entities.
- PUT replaces editable project fields.
- PATCH updates only supplied non-null fields. Explicit null values are treated as unchanged.
- Project IDs and creation timestamps are server-managed.
- Project owners and tech-stack skills are resolved through database repositories.
- Skill searches use case-insensitive matching.
- Unknown resource IDs return HTTP 404.
- Collection endpoints return HTTP 200, including empty collections.

## Verification Performed

Project module checks performed:
- Create, list, and retrieve projects.
- PUT and PATCH updates.
- Skill searches for Java and Spring Boot.
- Retrieve projects by developer ID.
- Invalid developer and project ID handling.
- Verify project data persists after application restart.
- Verify DTO response structure.

## Database Configuration
Configure your own PostgreSQL database locally. Do not commit database passwords or private credentials.
