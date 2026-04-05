-- Módulo de préstamos SGDE.
-- Script defensivo: solo crea tabla nueva si no existe y no altera estructuras preexistentes.

CREATE TABLE IF NOT EXISTS prestamo (
    id BIGSERIAL PRIMARY KEY,
    expediente_id BIGINT NOT NULL,
    dependencia_solicitante_id BIGINT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion_esperada DATE NOT NULL,
    fecha_devolucion_real DATE,
    estado VARCHAR(20) NOT NULL,
    observacion VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prestamo_expediente FOREIGN KEY (expediente_id) REFERENCES expediente (id)
);

CREATE INDEX IF NOT EXISTS idx_prestamo_estado ON prestamo (estado);
CREATE INDEX IF NOT EXISTS idx_prestamo_dependencia_solicitante_id ON prestamo (dependencia_solicitante_id);
CREATE INDEX IF NOT EXISTS idx_prestamo_expediente_id ON prestamo (expediente_id);
CREATE INDEX IF NOT EXISTS idx_prestamo_fecha_prestamo ON prestamo (fecha_prestamo);

-- No se altera ninguna tabla existente relacionada.
-- Si la tabla prestamo ya existe, no se recrea ni se modifica.

