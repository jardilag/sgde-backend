-- Módulo de series SGDE.
-- Script defensivo: solo crea si no existe y no altera estructuras preexistentes.

CREATE TABLE IF NOT EXISTS serie (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500),
    estado VARCHAR(20) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_serie_nombre ON serie (nombre);
CREATE INDEX IF NOT EXISTS idx_serie_estado ON serie (estado);

-- PostgreSQL no soporta IF NOT EXISTS para ADD CONSTRAINT en todas las versiones,
-- por seguridad no se ejecuta ALTER TABLE sobre tabla existente.
-- Si la tabla ya existe sin restricción UNIQUE para codigo, evaluar migración manual controlada.
