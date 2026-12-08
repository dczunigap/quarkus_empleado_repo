# Microservicio de Gestión de Empleados (Quarkus)

Microservicio backend RESTful desarrollado con **Java 21** y **Quarkus 3.36** para la gestión de registros de empleados. 
Arquitectura en capas, separación de contrato API mediante interfaces, records para los DTOs 
y pruebas unitarias automatizadas.

---

## Stack

* **Lenguaje:** Java 21 
* **Framework:** Quarkus 3.36.1 (JAX-RS / RESTEasy Jackson)
* **Persistencia:** Hibernate ORM con Panache
* **Bases de Datos:** PostgreSQL y H2 en memoria
* **Validaciones:** Hibernate Validator (`jakarta.validation`)
* **Documentación API:** Swagger UI
* **Pruebas Unitarias:** JUnit 5 y Mockito
* **Gestor de Construcción:** Apache Maven 

---

## Arquitectura del Proyecto

```text
src/
├── main/
│   ├── java/com/mx/
│   │   ├── api/          # Contrato REST (EmployeeApi) y Controlador (EmployeeResource)
│   │   ├── business/     # Lógica de negocio y operaciones transaccionales (EmployeeBusiness)
│   │   ├── dto/          # Clases Java para Creación, Actualización parcial y Respuesta
│   │   ├── entity/       # Entidades JPA mapeadas (EmployeeEntity)
│   │   ├── exception/    # Excepciones personalizadas de negocio (EmployeeNotFoundException)
│   │   └── repository/   # Repositorios de datos con Panache (EmployeeRepository)
│   └── resources/
│       ├── db/           # Scripts SQL de inicialización (schema.sql)
│       └── application.properties  # Configuración de App, PostgreSQL, perfil H2 y Logs
└── test/
    └── java/com/mx/
        └── business/     # Pruebas unitarias (EmployeeBusinessTest)
```

---

## Configuración de Base de Datos (PostgreSQL)

Antes de ejecutar la aplicación en modo desarrollo, crea el usuario, la base de datos y la tabla `employees` en PostgreSQL:

```sql
-- 1. Crear Usuario y Base de Datos (Ejecutar como superusuario postgres)
CREATE USER employee_user WITH PASSWORD 'EmployeePass2026!';

CREATE DATABASE employees_db
    WITH OWNER = employee_user
    ENCODING = 'UTF8'
    CONNECTION LIMIT = -1;

GRANT ALL PRIVILEGES ON DATABASE employees_db TO employee_user;

-- 2. Conectarse a employees_db y otorgar permisos de esquema
GRANT ALL ON SCHEMA public TO employee_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO employee_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO employee_user;

-- 3. Crear la Tabla de Empleados
CREATE TABLE IF NOT EXISTS employees (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100),
    last_name VARCHAR(100) NOT NULL,
    second_last_name VARCHAR(100),
    age INTEGER NOT NULL,
    gender VARCHAR(20) NOT NULL,
    birth_date DATE NOT NULL,
    position VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 4. Creacion del indice para consultas parciales
CREATE INDEX IF NOT EXISTS idx_employees_first_name ON employees (LOWER(first_name));
```

---

## Configuración de la Aplicación (`application.properties`)

El microservicio utiliza **PostgreSQL** por defecto y cambia automáticamente a una base de datos **H2 en memoria** al ejecutar las pruebas. Las credenciales de base de datos soportan variables de entorno para entornos productivos:

```properties
# Servidor HTTP
quarkus.http.port=8080

# Datasource PostgreSQL (Desarrollo / Producción)
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=\${DB_USER:employee_user}
quarkus.datasource.password=\${DB_PASSWORD:EmployeePass2026!}
quarkus.datasource.jdbc.url=\${DB_URL:jdbc:postgresql://localhost:5432/employees_db}
quarkus.hibernate-orm.database.generation=validate
quarkus.hibernate-orm.log.sql=true

# Perfil H2 en Memoria (Pruebas Automatizadas)
%test.quarkus.datasource.db-kind=h2
%test.quarkus.datasource.jdbc.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
%test.quarkus.datasource.username=sa
%test.quarkus.datasource.password=
%test.quarkus.hibernate-orm.database.generation=drop-and-create

# Configuración de Logs
quarkus.log.level=INFO
quarkus.log.category."com.mx".level=DEBUG
quarkus.log.console.format=%d{yyyy-MM-dd HH:mm:ss} %-5p [%c{2.}] (%t) %s%e%n

# OpenAPI / Swagger UI
quarkus.swagger-ui.always-include=true
```

---

## Instalación y Ejecución

### Prerrequisitos
* **JDK 21** instalado y configurado en `JAVA_HOME`.
* **PostgreSQL** ejecutándose localmente en el puerto `5432` (con la base `employees_db` inicializada).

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

## Endpoints de la API y Ejemplos de Uso

Una vez iniciado el servicio en `http://localhost:8080`, Swagger `http://localhost:8080/q/swagger-ui`.

| Método | Endpoint | Descripción | Código HTTP Éxito |
| :--- | :--- | :--- | :--- |
| `GET` | `/employees` | Obtiene el listado de todos los empleados registrados | `200 OK` |
| `GET` | `/employees/{id}` | Recupera el detalle de un empleado por su ID | `200 OK` |
| `GET` | `/employees/search?name={name}` | Búsqueda parcial por primer nombre (insensible a mayúsculas) | `200 OK` |
| `POST` | `/employees` | Inserta uno o varios empleados en una misma petición | `201 Created` |
| `PUT` | `/employees/{id}` | Actualiza todos o algunos campos de un empleado | `200 OK` |
| `DELETE` | `/employees/{id}` | Elimina un empleado por su ID | `204 No Content` |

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

---
