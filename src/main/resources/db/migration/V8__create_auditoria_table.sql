-- Módulo de auditoría SGDE.
-- Script defensivo: crea tabla solo si no existe y no altera esquemas existentes.

CREATE TABLE IF NOT EXISTS auditoria (
    id BIGSERIAL PRIMARY KEY,
    usuario VARCHAR(100) NOT NULL,
    entidad_afectada VARCHAR(100) NOT NULL,
    accion VARCHAR(60) NOT NULL,
    descripcion VARCHAR(2000),
    fecha_evento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_auditoria_usuario ON auditoria (usuario);
CREATE INDEX IF NOT EXISTS idx_auditoria_entidad_afectada ON auditoria (entidad_afectada);
CREATE INDEX IF NOT EXISTS idx_auditoria_accion ON auditoria (accion);
CREATE INDEX IF NOT EXISTS idx_auditoria_fecha_evento ON auditoria (fecha_evento);

-- Si la tabla auditoria ya existe, no se altera ni se recrea.
-- Se evita ALTER TABLE destructivo sobre otras tablas existentes.

