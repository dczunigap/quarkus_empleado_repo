# Microservicio de Gestión de Empleados (Quarkus)

Microservicio backend RESTful desarrollado con **Java 21** y **Quarkus 3.36** para la gestión de registros de empleados.
Arquitectura en capas, separación de contrato API mediante interfaces, records para los DTOs, manejo global de excepciones, registro de headers en logs y pruebas unitarias automatizadas.

---

## Stack

* **Lenguaje:** Java 21
* **Framework:** Quarkus 3.36.1 (JAX-RS / RESTEasy Jackson)
* **Persistencia:** Hibernate ORM con Panache
* **Bases de Datos:** PostgreSQL y H2 en memoria
* **Validaciones:** Hibernate Validator (`jakarta.validation`)
* **Observabilidad y Documentación:** Swagger UI, SmallRye Health y Log de Headers
* **Pruebas Unitarias:** JUnit 5 y Mockito
* **Gestor de Construcción:** Apache Maven

---

## Arquitectura del Proyecto

```text
src/
├── main/
│   ├── java/com/mx/
│   │   ├── api/          # Contrato REST (EmployeeApi) y Controlador (EmployeeService)
│   │   ├── business/     # Lógica de negocio, validaciones y operaciones transaccionales (EmployeeBusiness)
│   │   ├── dto/          # Java Records para Creación, Actualización parcial y Respuesta
│   │   ├── entity/       # Entidades JPA mapeadas (EmployeeEntity)
│   │   ├── exceptions/   # Excepciones de negocio, ErrorResponse y GlobalExceptionMapper
│   │   ├── filter/       # Filtro HTTP para registro de headers y X-Correlation-ID (HeaderLoggingFilter)
│   │   └── repository/   # Repositorios de datos con Panache (EmployeeRepository)
│   └── resources/
│       ├── db/           # Scripts SQL de inicialización (schema.sql)
│       └── application.properties  # Configuración de App, PostgreSQL, perfil H2 y Logs
├── test/
│   └── java/com/mx/
│       └── business/     # Pruebas unitarias (EmployeeBusinessTest)
```

---

## Configuración de Base de Datos (PostgreSQL)

Antes de ejecutar la aplicación en modo desarrollo, ejecuta el script (`src/main/resources/db/schema.sql`) para crear el usuario, la base de datos `empleados_db` y la tabla `employees` en PostgreSQL:

```sql
-- 1. Crear Usuario y Base de Datos (Ejecutar como superusuario postgres)
CREATE USER quarkus_user WITH PASSWORD 'TuPasswordSegura123!';

CREATE DATABASE empleados_db
    WITH OWNER = quarkus_user
    ENCODING = 'UTF8'
    CONNECTION LIMIT = -1;

GRANT ALL PRIVILEGES ON DATABASE empleados_db TO quarkus_user;

-- 2. Conectarse a empleados_db y otorgar permisos de esquema
\(\c\) empleados_db
GRANT ALL ON SCHEMA public TO quarkus_user;

-- 3. Crear la Tabla de Empleados
CREATE TABLE IF NOT EXISTS employees (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100),
    last_name VARCHAR(100) NOT NULL,
    second_last_name VARCHAR(100),
    age INTEGER NOT NULL CHECK (age >= 18 AND age <= 100),
    gender VARCHAR(20) NOT NULL,
    birth_date DATE NOT NULL,
    position VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 4. Creación del índice para consultas parciales
CREATE INDEX IF NOT EXISTS idx_employees_first_name ON employees (LOWER(first_name));

-- 5. Otorgar propiedad y permisos sobre tabla y secuencia
GRANT ALL PRIVILEGES ON TABLE public.employees TO quarkus_user;
GRANT USAGE, SELECT, UPDATE ON SEQUENCE public.employees_id_seq TO quarkus_user;
ALTER TABLE public.employees OWNER TO quarkus_user;
ALTER SEQUENCE public.employees_id_seq OWNER TO quarkus_user;
```

---

## Configuración de la Aplicación (`application.properties`)

El microservicio utiliza **PostgreSQL (`empleados_db`)** por defecto y cambia automáticamente a una base de datos **H2 en memoria** al ejecutar las pruebas (`%test`). Las credenciales soportan variables de entorno para entornos productivos:

```properties
# Servidor HTTP
quarkus.http.port=8080

# Datasource PostgreSQL (Desarrollo / Producción)
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=${DB_USER:quarkus_user}
quarkus.datasource.password=${DB_PASSWORD:TuPasswordSegura123!}
quarkus.datasource.jdbc.url=${DB_URL:jdbc:postgresql://localhost:5432/empleados_db}
quarkus.hibernate-orm.database.generation=validate
quarkus.hibernate-orm.log.sql=true

# Perfil H2 en Memoria (Pruebas Automatizadas)
%test.quarkus.datasource.db-kind=h2
%test.quarkus.datasource.jdbc.url=jdbc:h2:mem:empleados_test_db;DB_CLOSE_DELAY=-1
%test.quarkus.datasource.username=sa
%test.quarkus.datasource.password=sa
%test.quarkus.hibernate-orm.database.generation=drop-and-create

# Configuración de Logs (con trazabilidad X-Correlation-ID)
quarkus.log.level=INFO
quarkus.log.category."com.mx".level=DEBUG
quarkus.log.console.format=%d{yyyy-MM-dd HH:mm:ss} %-5p [%X{correlationId}] [%c{2.}] (%t) %s%e%n

# OpenAPI / Swagger UI
quarkus.swagger-ui.always-include=true
quarkus.smallrye-openapi.info-title=API Manager Employees
quarkus.smallrye-openapi.info-version=1.0.0
quarkus.smallrye-openapi.info-description=Full CRUD to manage Employees with Quarkus, PostgreSQL and H2.
```

---

## Instalación y Ejecución

### Prerrequisitos
* **JDK 21** instalado y configurado en `JAVA_HOME`.
* **PostgreSQL** ejecutándose localmente en el puerto `5432` (con la base `empleados_db` inicializada).

### Ejecución desde Terminal
**Iniciar en Modo Desarrollo (Live Reload):**
```bash
./mvnw quarkus:dev
```

**Empaquetar y Ejecutar en Modo Producción:**
```bash
./mvnw clean package -DskipTests
java -jar target/quarkus-app/quarkus-run.jar
```

---

## Ejecución de Pruebas Unitarias

* **Desde Terminal:**
  ```bash
  ./mvnw test
  ```

---

## Endpoints de la API, Observabilidad y Ejemplos de Uso

Una vez iniciado el servicio en `http://localhost:8080`:
* **Swagger UI:** `http://localhost:8080/q/swagger-ui`
* **Health Check:** `http://localhost:8080/q/health`

| Método | Endpoint | Descripción | Código HTTP Éxito |
| :--- | :--- | :--- | :--- |
| `GET` | `/employees` | Obtiene el listado de todos los empleados registrados | `200 OK` |
| `GET` | `/employees/{id}` | Recupera el detalle de un empleado por su ID | `200 OK` |
| `GET` | `/employees/search?name={name}` | Búsqueda parcial por primer nombre (insensible a mayúsculas) | `200 OK` |
| `POST` | `/employees` | Inserta uno o varios empleados en una misma petición | `201 Created` |
| `PUT` | `/employees/{id}` | Actualiza todos o algunos campos de un empleado | `200 OK` |
| `DELETE` | `/employees/{id}` | Elimina un empleado por su ID | `204 No Content` |
| `GET` | `/q/health` | Verifica estado de salud del microservicio y conexión a PostgreSQL | `200 UP` |

### Ejemplo de Petición: Crear Empleado(s) (`POST /employees`)
*(Nota: el campo `birthDate` debe enviarse en formato `dd-MM-yyyy`)*

```json
[
  {
    "firstName": "Carlos",
    "middleName": "Alberto",
    "lastName": "Gomez",
    "secondLastName": "Perez",
    "age": 32,
    "gender": "Male",
    "birthDate": "15-05-1994",
    "position": "Senior Java Developer",
    "active": true
  }
]
```

### Ejemplo de Petición: Actualización Parcial (`PUT /employees/1`)
```json
{
  "age": 33,
  "position": "Lead Java Architect"
}
```

### Manejo Global de Errores (`ErrorResponse`)
Las excepciones de validación (`400 Bad Request`), 
recursos no encontrados (`404 Not Found`) 
o errores internos (`500 Internal Server Error`) 
son interceptadas por `GlobalExceptionMapper` devolviendo un formato json:

```json
{
  "timestamp": "08-12-2026 19:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with ID: 99",
  "path": "/employees/99",
  "details": []
}
```

---
