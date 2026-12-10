# Blog Application

Microservices-based blog platform built with Spring Boot. Services own their own PostgreSQL databases and can be run locally or deployed with Docker / Kubernetes.

Blogs and comments store a `userId` that references a user created in **user-service** (logical reference across services, not a cross-DB foreign key).

## Architecture

```
┌──────────────┐   ┌──────────────┐   ┌──────────────┐   ┌──────────────┐
│ user-service │   │   blog-app   │   │   comment    │   │   reaction   │
│    :8084     │   │    :8080     │   │    :8081     │   │    :8082     │
└──────┬───────┘   └──────┬───────┘   └──────┬───────┘   └──────┬───────┘
       │                  │                  │                  │
       ▼                  ▼                  ▼                  ▼
  PostgreSQL         PostgreSQL         PostgreSQL         PostgreSQL
  (user_db)          (blog)             (comment)          (reaction)
```

| Service       | Port | Database   | Base path        | Status        |
|---------------|------|------------|------------------|---------------|
| user-service  | 8084 | `user_db`  | `/api/users`     | Ready         |
| blog-app      | 8080 | `blog`     | `/api/blogs`     | Ready         |
| comment       | 8081 | `comment`  | `/api/comments`  | Ready         |
| reaction      | 8082 | `reaction` | —                | Scaffold only |

## Prerequisites

- Java 21+
- Maven 3.9+ (or use the included `./mvnw` wrappers)
- PostgreSQL 14+
- Docker (optional, for images)
- kubectl + a Kubernetes cluster (optional, for K8s)

## Project structure

```
Blog_Application/
├── pom.xml            # Aggregator POM (all modules)
├── blog-app/          # Blog CRUD microservice
├── comment/           # Comment CRUD microservice
├── user-service/      # User registration & management
├── reaction/          # Reaction service (scaffold)
└── kubernetes/       # Namespace, deployments, services
```

## Database setup

Create the databases:

```bash
createdb blog
createdb comment
createdb user_db
createdb reaction
```

Credentials default to local values in each `application.properties`, and can be overridden:

```bash
export DB_USERNAME=your_postgres_user
export DB_PASSWORD=your_postgres_password
```

Optional: override JDBC URL per process (defaults shown):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/blog       # blog-app
export DB_URL=jdbc:postgresql://localhost:5432/comment    # comment
export DB_URL=jdbc:postgresql://localhost:5432/user_db    # user-service
export DB_URL=jdbc:postgresql://localhost:5432/reaction   # reaction
```

Schema is created/updated automatically via `spring.jpa.hibernate.ddl-auto=update`.

If you already had `blogs` / `comments` tables before `userId` was added, either restart the services with empty tables or add the column manually:

```sql
-- blog DB
ALTER TABLE blogs ADD COLUMN IF NOT EXISTS user_id BIGINT;
UPDATE blogs SET user_id = 1 WHERE user_id IS NULL;
ALTER TABLE blogs ALTER COLUMN user_id SET NOT NULL;

-- comment DB
ALTER TABLE comments ADD COLUMN IF NOT EXISTS user_id BIGINT;
UPDATE comments SET user_id = 1 WHERE user_id IS NULL;
ALTER TABLE comments ALTER COLUMN user_id SET NOT NULL;
```

## Run locally

Start each service from its module directory:

```bash
cd user-service && ./mvnw spring-boot:run
cd blog-app     && ./mvnw spring-boot:run
cd comment      && ./mvnw spring-boot:run
cd reaction     && ./mvnw spring-boot:run   # scaffold only
```

Or run the `*Application` main classes from your IDE.

> Restart the process after adding or changing `@RestControllerAdvice` / exception handlers — without DevTools, `spring-boot:run` does not hot-reload new classes.

## API reference

### User service (`http://localhost:8084`)

| Method | Endpoint              | Description        |
|--------|-----------------------|--------------------|
| POST   | `/api/users/register` | Register user      |
| GET    | `/api/users`          | List all users     |
| GET    | `/api/users/{id}`     | Get user by ID     |
| PUT    | `/api/users/{id}`     | Update user        |
| DELETE | `/api/users/{id}`     | Delete user        |

**Register body:**

```json
{
  "name": "Gaurav",
  "email": "gaurav@example.com",
  "password": "password123"
}
```

Duplicate email returns **409 Conflict**.

### Blog (`http://localhost:8080`)

| Method | Endpoint          | Description      |
|--------|-------------------|------------------|
| GET    | `/api/blogs`      | List all blogs   |
| GET    | `/api/blogs/{id}` | Get blog by ID   |
| POST   | `/api/blogs`      | Create blog      |
| PUT    | `/api/blogs/{id}` | Update blog      |
| DELETE | `/api/blogs/{id}` | Delete blog      |

**Create / update body:**

```json
{
  "title": "My first post",
  "content": "Hello world",
  "userId": 1
}
```

### Comment (`http://localhost:8081`)

| Method | Endpoint                      | Description         |
|--------|-------------------------------|---------------------|
| GET    | `/api/comments`               | List all comments   |
| GET    | `/api/comments/{id}`          | Get comment by ID   |
| GET    | `/api/comments/blog/{blogId}` | Comments for a blog |
| POST   | `/api/comments`               | Create comment      |
| PUT    | `/api/comments/{id}`          | Update comment      |
| DELETE | `/api/comments/{id}`          | Delete comment      |

**Create body:**

```json
{
  "blogId": 1,
  "content": "Nice post!",
  "userId": 1
}
```

**Update body:**

```json
{
  "content": "Updated comment",
  "userId": 1
}
```

## Docker

Build JARs, then images (blog & comment currently have Dockerfiles):

```bash
cd blog-app
./mvnw -DskipTests package
docker build -t blog-service:1.0 .

cd ../comment
./mvnw -DskipTests package
docker build -t comment-service:1.0 .
```

## Kubernetes

Manifests live under `kubernetes/` and target the `blog-platform` namespace (blog & comment):

```bash
kubectl apply -f kubernetes/namespace.yml
kubectl apply -f kubernetes/blog-deployment.yaml
kubectl apply -f kubernetes/blog-service.yaml
kubectl apply -f kubernetes/comment-deployment.yaml
kubectl apply -f kubernetes/comment-service.yaml
```

> Ensure images `blog-service:1.0` and `comment-service:1.0` are available to the cluster. Configure DB connectivity and credentials for pods (ConfigMap/Secret + env) before apps will start in-cluster.

## Tech stack

- Java 21
- Spring Boot 4.x (Web, Data JPA, Validation, Security on user-service)
- PostgreSQL
- Lombok
- Docker & Kubernetes
