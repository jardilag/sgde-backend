-- Módulo de archivos SGDE
-- Script defensivo: crea estructura solo si no existe.

CREATE TABLE IF NOT EXISTS stored_file (
    id BIGSERIAL PRIMARY KEY,
    object_key VARCHAR(255) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size BIGINT NOT NULL,
    bucket_name VARCHAR(63) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_stored_file_original_filename ON stored_file (original_filename);
CREATE INDEX IF NOT EXISTS idx_stored_file_created_at ON stored_file (created_at);

-- Nota: No se aplican ALTER TABLE sobre posibles estructuras existentes para evitar cambios destructivos.

