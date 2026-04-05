-- Módulo de subseries SGDE.
-- Script defensivo: solo crea si no existe y no altera estructuras preexistentes.

CREATE TABLE IF NOT EXISTS subserie (
    id BIGSERIAL PRIMARY KEY,
    serie_id BIGINT NOT NULL,
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    tiempo_retencion_gestion INTEGER NOT NULL,
    tiempo_retencion_central INTEGER NOT NULL,
    disposicion_final VARCHAR(50) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    CONSTRAINT uq_subserie_serie_codigo UNIQUE (serie_id, codigo),
    CONSTRAINT fk_subserie_serie FOREIGN KEY (serie_id) REFERENCES serie (id)
);

CREATE INDEX IF NOT EXISTS idx_subserie_serie_id ON subserie (serie_id);
CREATE INDEX IF NOT EXISTS idx_subserie_nombre ON subserie (nombre);
CREATE INDEX IF NOT EXISTS idx_subserie_estado ON subserie (estado);

-- Si la tabla ya existe, no se ejecuta ALTER TABLE para evitar cambios destructivos.
-- Si PostgreSQL en el entorno destino no permitiera IF NOT EXISTS para algún objeto,
-- se mantiene esta migración solo para tablas nuevas y sin modificar esquemas existentes.

