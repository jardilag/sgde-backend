-- Módulo de usuarios SGDE.
-- Script defensivo: crea tabla solo si no existe y no altera esquemas existentes.

CREATE TABLE IF NOT EXISTS usuario (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    rol VARCHAR(40) NOT NULL,
    dependencia VARCHAR(120) NOT NULL,
    activo BOOLEAN NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_usuario_email ON usuario (email);
CREATE INDEX IF NOT EXISTS idx_usuario_nombre ON usuario (nombre);
CREATE INDEX IF NOT EXISTS idx_usuario_rol ON usuario (rol);
CREATE INDEX IF NOT EXISTS idx_usuario_dependencia ON usuario (dependencia);

-- Si la tabla usuario ya existe, no se altera ni se recrea.
-- Se evita ALTER TABLE destructivo sobre otras tablas existentes.

