# SGDE Backend

Base modular para SGDE con Java 21, Spring Boot, JPA, Flyway, Security, MinIO y OpenAPI.

## Módulo incluido

- `files`: carga, consulta, descarga y eliminación de archivos con metadatos en PostgreSQL y contenido en MinIO.

## Estructura de paquetes

- `com.sgde.controller`
- `com.sgde.service`
- `com.sgde.service.impl`
- `com.sgde.repository`
- `com.sgde.entity`
- `com.sgde.dto.request`
- `com.sgde.dto.response`
- `com.sgde.mapper`
- `com.sgde.exception`
- `com.sgde.config`
- `com.sgde.util`

## Configuración mínima

Se soporta configuración por variables de entorno:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `MINIO_URL`
- `MINIO_ACCESS_KEY`
- `MINIO_SECRET_KEY`
- `MINIO_DEFAULT_BUCKET`

## Ejecutar pruebas

```powershell
.\mvnw.cmd test
```

## Ejecutar aplicación

```powershell
.\mvnw.cmd spring-boot:run
```

## Swagger

- UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

