# AutoRegistro API v1.2 — Spring Boot + PostgreSQL

Backend oficial compatible 1:1 con los modelos de Android (`Registro.kt`, `CatalogosResponse`, escala `0..4`, sincronización offline-first y detección de valores críticos).

## 1. Levantar y Probar
```bash
docker compose up -d
mvn test
mvn spring-boot:run
```
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Usuario Demo precargado:** `demo@lemac.test` / `Demo1234!`
- **Admin precargado:** `admin@lemac.test` / `ClaveAdminSegura123!`
