-- Módulo de documentos SGDE.
-- Script defensivo: solo crea tabla nueva si no existe y no altera estructuras preexistentes.

CREATE TABLE IF NOT EXISTS documento (
    id BIGSERIAL PRIMARY KEY,
    numero_radicado VARCHAR(60),
    tipo_radicado VARCHAR(60) NOT NULL,
    tipo_documento VARCHAR(100) NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    fecha_documento DATE NOT NULL,
    dependencia_id BIGINT NOT NULL,
    observacion VARCHAR(1000),
    archivo_object_key VARCHAR(255) NOT NULL,
    archivo_nombre_original VARCHAR(255) NOT NULL,
    archivo_content_type VARCHAR(100) NOT NULL,
    archivo_tamanio BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expediente_id BIGINT,
    CONSTRAINT fk_documento_expediente FOREIGN KEY (expediente_id) REFERENCES expediente (id)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_documento_numero_radicado ON documento (numero_radicado);
CREATE INDEX IF NOT EXISTS idx_documento_tipo_radicado ON documento (tipo_radicado);
CREATE INDEX IF NOT EXISTS idx_documento_dependencia_id ON documento (dependencia_id);
CREATE INDEX IF NOT EXISTS idx_documento_titulo ON documento (titulo);
CREATE INDEX IF NOT EXISTS idx_documento_fecha_documento ON documento (fecha_documento);
CREATE INDEX IF NOT EXISTS idx_documento_expediente_id ON documento (expediente_id);

-- Si la tabla ya existe, no se altera ni recrea.
-- Se evita ALTER TABLE destructivo sobre tablas relacionadas existentes.

