# SGDE Backend

Base modular para SGDE con Java 21, Spring Boot, JPA, Flyway, Security, MinIO y OpenAPI.

## Arranque rapido (primera vez)

Si acabas de clonar el proyecto, sigue estos pasos en orden:

1. Verifica que PostgreSQL este arriba en `localhost:5432` y crea la base `sgde`.
2. Verifica que MinIO este arriba en `localhost:9000`.
3. Configura variables de entorno y ejecuta el backend.

```powershell
$env:JAVA_HOME='C:\Users\Edwin Ruiz\.jdk\jdk-21.0.8'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$env:DB_URL='jdbc:postgresql://localhost:5432/sgde'
$env:DB_USER='postgres'
$env:DB_PASSWORD='postgres'
$env:MINIO_URL='http://localhost:9000'
$env:MINIO_ACCESS_KEY='minioadmin'
$env:MINIO_SECRET_KEY='minioadmin'
.\mvnw.cmd spring-boot:run
```

Comprobaciones rapidas:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI: `http://localhost:8080/v3/api-docs`

## Requisitos para ejecutar en local

Para que la aplicación arranque sin problemas en una instalación nueva, necesitas tener disponibles estos componentes:

- Java 21
- PostgreSQL Server ejecutándose localmente en el puerto `5432`
- MinIO Server ejecutándose localmente en el puerto `9000`
- Maven Wrapper incluido en el repositorio (`mvnw.cmd`)

Importante: `psqlODBC` no reemplaza al servidor PostgreSQL. Para este proyecto hace falta el motor PostgreSQL corriendo como servicio o proceso local.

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

Si no defines variables de entorno, la aplicación usa estos valores por defecto:

- `DB_URL=jdbc:postgresql://localhost:5432/sgde`
- `DB_USER=postgres`
- `DB_PASSWORD=postgres`
- `MINIO_URL=http://localhost:9000`
- `MINIO_ACCESS_KEY=minioadmin`
- `MINIO_SECRET_KEY=minioadmin`
- `MINIO_DEFAULT_BUCKET=sgde-files`

## Instalación y arranque local

1. Instala Java 21 y confirma que el terminal lo está usando con `java -version`.
2. Instala PostgreSQL Server y deja el servicio activo.
3. Crea la base de datos `sgde`.
4. Arranca MinIO Server en `localhost:9000`.
5. Ejecuta la aplicación con el wrapper de Maven.

### MinIO rápido (Windows)

Si no tienes MinIO instalado, puedes levantarlo rápido descargando el binario oficial para Windows y ejecutándolo con estas variables:

```powershell
$env:MINIO_ROOT_USER='minioadmin'
$env:MINIO_ROOT_PASSWORD='minioadmin'
./minio.exe server ./minio-data --console-address ":9001"
```

Con esta ejecución local:

- API MinIO queda en `http://localhost:9000`
- Consola MinIO queda en `http://localhost:9001`
- Usuario y clave: `minioadmin` / `minioadmin`

Ejemplo en PowerShell:

```powershell
$env:JAVA_HOME='C:\Users\Edwin Ruiz\.jdk\jdk-21.0.8'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$env:DB_URL='jdbc:postgresql://localhost:5432/sgde'
$env:DB_USER='postgres'
$env:DB_PASSWORD='postgres'
$env:MINIO_URL='http://localhost:9000'
$env:MINIO_ACCESS_KEY='minioadmin'
$env:MINIO_SECRET_KEY='minioadmin'
.\mvnw.cmd spring-boot:run
```

Para crear la base `sgde` con `psql`:

```powershell
$env:PGPASSWORD='postgres'
psql -h localhost -U postgres -d postgres -c "CREATE DATABASE sgde;"
```

## Troubleshooting

- Error `release version 21 not supported`: el terminal no está usando Java 21.
- Error `Connection to localhost:5432 refused`: PostgreSQL no está activo o la base `sgde` no existe.
- Error `Connection to localhost:9000 refused`: MinIO no está levantado.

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

