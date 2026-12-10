# Blog Application

Microservices-based blog platform with two Spring Boot services: **blog-app** (posts) and **comment** (comments linked by blog ID). Each service uses its own PostgreSQL database and can be run locally or deployed with Docker / Kubernetes.

## Architecture

```
┌─────────────┐     ┌──────────────┐
│  blog-app   │     │   comment    │
│  :8080      │     │   :8081      │
└──────┬──────┘     └──────┬───────┘
       │                   │
       ▼                   ▼
  PostgreSQL           PostgreSQL
  (blog)               (comment)
```

| Service   | Port | Database | Base path        |
|-----------|------|----------|------------------|
| blog-app  | 8080 | `blog`   | `/api/blogs`     |
| comment   | 8081 | `comment`| `/api/comments`  |

## Prerequisites

- Java 21+
- Maven 3.9+ (or use the included `./mvnw` wrappers)
- PostgreSQL 14+
- Docker (optional, for images)
- kubectl + a Kubernetes cluster (optional, for K8s)

## Project structure

```
Blog_Application/
├── blog-app/          # Blog CRUD microservice
├── comment/           # Comment CRUD microservice
└── kubernetes/       # Namespace, deployments, services
```

## Database setup

Create the databases:

```bash
createdb blog
createdb comment
```

Set credentials as environment variables (required by both services):

```bash
export DB_USERNAME=your_postgres_user
export DB_PASSWORD=your_postgres_password
```

Optional: override JDBC URLs (defaults shown):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/blog      # for blog-app
export DB_URL=jdbc:postgresql://localhost:5432/comment   # for comment
```

Schema is created/updated automatically via `spring.jpa.hibernate.ddl-auto=update`.

## Run locally

### Blog service

```bash
cd blog-app
./mvnw spring-boot:run
```

### Comment service

```bash
cd comment
./mvnw spring-boot:run
```

Or run `BlogAppApplication` / `CommentApplication` from your IDE with the same env vars set.

## API reference

### Blog (`http://localhost:8080`)

| Method | Endpoint         | Description      |
|--------|------------------|------------------|
| GET    | `/api/blogs`     | List all blogs   |
| GET    | `/api/blogs/{id}`| Get blog by ID   |
| POST   | `/api/blogs`     | Create blog      |
| PUT    | `/api/blogs/{id}`| Update blog      |
| DELETE | `/api/blogs/{id}`| Delete blog      |

**Create blog body:**

```json
{
  "title": "My first post",
  "content": "Hello world"
}
```

### Comment (`http://localhost:8081`)

| Method | Endpoint                      | Description              |
|--------|-------------------------------|--------------------------|
| GET    | `/api/comments`               | List all comments        |
| GET    | `/api/comments/{id}`          | Get comment by ID        |
| GET    | `/api/comments/blog/{blogId}` | Comments for a blog      |
| POST   | `/api/comments`               | Create comment           |
| PUT    | `/api/comments/{id}`          | Update comment           |
| DELETE | `/api/comments/{id}`          | Delete comment           |

**Create comment body:**

```json
{
  "blogId": 1,
  "content": "Nice post!"
}
```

## Docker

Build JARs, then images:

```bash
# Blog
cd blog-app
./mvnw -DskipTests package
docker build -t blog-service:1.0 .

# Comment
cd ../comment
./mvnw -DskipTests package
docker build -t comment-service:1.0 .
```

## Kubernetes

Manifests live under `kubernetes/` and target the `blog-platform` namespace.

```bash
kubectl apply -f kubernetes/namespace.yml
kubectl apply -f kubernetes/blog-deployment.yaml
kubectl apply -f kubernetes/blog-service.yaml
kubectl apply -f kubernetes/comment-deployment.yaml
kubectl apply -f kubernetes/comment-service.yaml
```

> Ensure images `blog-service:1.0` and `comment-service:1.0` are available to the cluster (e.g. load into Minikube/Kind, or push to a registry and update the deployment image refs). Database connectivity and `DB_USERNAME` / `DB_PASSWORD` still need to be configured for pods (ConfigMap/Secret + env) before the apps will start successfully in-cluster.

## Tech stack

- Java 21
- Spring Boot 4.x (Web, Data JPA, Validation)
- PostgreSQL
- Lombok
- Docker & Kubernetes
