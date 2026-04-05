-- Módulo de transferencias SGDE.
-- Script defensivo: solo crea tablas nuevas si no existen y no altera estructuras preexistentes.

CREATE TABLE IF NOT EXISTS transferencia (
    id BIGSERIAL PRIMARY KEY,
    tipo_transferencia VARCHAR(20) NOT NULL,
    fecha_transferencia DATE NOT NULL,
    observacion VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transferencia_expediente (
    transferencia_id BIGINT NOT NULL,
    expediente_id BIGINT NOT NULL,
    PRIMARY KEY (transferencia_id, expediente_id),
    CONSTRAINT fk_transferencia_expediente_transferencia FOREIGN KEY (transferencia_id) REFERENCES transferencia (id),
    CONSTRAINT fk_transferencia_expediente_expediente FOREIGN KEY (expediente_id) REFERENCES expediente (id)
);

CREATE INDEX IF NOT EXISTS idx_transferencia_tipo_transferencia ON transferencia (tipo_transferencia);
CREATE INDEX IF NOT EXISTS idx_transferencia_fecha_transferencia ON transferencia (fecha_transferencia);
CREATE INDEX IF NOT EXISTS idx_transferencia_expediente_expediente_id ON transferencia_expediente (expediente_id);

-- No se altera ninguna tabla existente relacionada.
-- Si las tablas ya existían, no se recrean ni se modifican.

