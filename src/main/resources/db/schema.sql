-- 1. Crear Usuario y Base de Datos (Ejecutar como superusuario postgres)
CREATE USER quarkus_user WITH PASSWORD 'TuPasswordSegura123!';

CREATE DATABASE empleados_db
    WITH OWNER = quarkus_user
    ENCODING = 'UTF8'
    CONNECTION LIMIT = -1;

GRANT ALL PRIVILEGES ON DATABASE empleados_db TO quarkus_user;

-- 2. Conectarse a empleados_db y configurar permisos
\c empleados_db

GRANT ALL ON SCHEMA public TO quarkus_user;

-- 3. Crear Tabla de Empleados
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

CREATE INDEX IF NOT EXISTS idx_employees_first_name ON employees (LOWER(first_name));

-- 4. Otorgar propiedad y permisos de tabla y secuencia
GRANT ALL PRIVILEGES ON TABLE public.employees TO quarkus_user;
GRANT USAGE, SELECT, UPDATE ON SEQUENCE public.employees_id_seq TO quarkus_user;
ALTER TABLE public.employees OWNER TO quarkus_user;
ALTER SEQUENCE public.employees_id_seq OWNER TO quarkus_user;
