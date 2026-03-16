# TimeCapsule

Backend REST API for storing personal memories with tags, media and locations.

This project was created as a university thesis project. The goal of the system is to allow users to store and organize personal memories with additional context such as tags, locations and media attachments.

---

## Technologies

- Java
- Spring Boot
- Maven
- PostgreSQL
- Flyway
- Docker

---

## Features

- Create and manage memories
- Tag memories
- Assign locations
- Attach media
- Filter memories
- Pagination support

---

## Project Structure

```
src/main/java/com/example/timecapsule

api        – REST controllers  
service    – business logic  
config     – application configuration
```

---

## Running the Application

### Start database

```
docker compose up
```

### Run backend

```
./mvnw spring-boot:run
```

The API will start at:

```
http://localhost:8080
```

---

## Example API Endpoints

```
GET /api/memories
GET /api/memories/rich
POST /api/memories
PATCH /api/memories/{id}
PUT /api/memories/{id}/location
```

---

## Author

Hromjak Robert  
