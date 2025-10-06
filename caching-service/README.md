# Caching Service (LRU eviction -> DB)

Small Spring Boot app demonstrating an in-memory LRU cache with eviction to a persistent store (H2) when cache size exceeds configured threshold.

## Features
- Configurable max in-memory entries (`cache.max-size`).
- LRU eviction implemented using `LinkedHashMap` (access-order).
- Evicted entries are synchronously persisted to DB.
- REST API endpoints to add/get/delete/clear entities.
- Swagger/OpenAPI available and configurable via `app.swagger.enabled`.
- Unit/integration tests demonstrating basic behavior.


Swagger UI: `http://localhost:8080/swagger-ui/index.html` (if enabled)

H2 console: `http://localhost:8080/h2-console` (jdbc url in application.yml)
