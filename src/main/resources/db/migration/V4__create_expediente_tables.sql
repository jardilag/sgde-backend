-- Módulo de expedientes SGDE.
-- Script defensivo: solo crea tablas nuevas si no existen y no altera estructuras preexistentes.

CREATE TABLE IF NOT EXISTS expediente (
    id BIGSERIAL PRIMARY KEY,
    codigo_expediente VARCHAR(60) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    fecha_apertura DATE NOT NULL,
    fecha_cierre DATE,
    estado_actual VARCHAR(20) NOT NULL,
    dependencia_id BIGINT NOT NULL,
    subserie_id BIGINT NOT NULL,
    observacion VARCHAR(1000)
);

CREATE TABLE IF NOT EXISTS historial_expediente (
    id BIGSERIAL PRIMARY KEY,
    expediente_id BIGINT NOT NULL,
    accion VARCHAR(30) NOT NULL,
    estado_anterior VARCHAR(20),
    estado_nuevo VARCHAR(20) NOT NULL,
    descripcion VARCHAR(1000),
    fecha_movimiento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historial_expediente_expediente FOREIGN KEY (expediente_id) REFERENCES expediente (id)
);

CREATE TABLE IF NOT EXISTS documento_expediente (
    id BIGSERIAL PRIMARY KEY,
    expediente_id BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    tipo_documento VARCHAR(100) NOT NULL,
    radicado_id VARCHAR(60),
    tamanio BIGINT NOT NULL,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_documento_expediente_expediente FOREIGN KEY (expediente_id) REFERENCES expediente (id)
);

CREATE INDEX IF NOT EXISTS idx_expediente_dependencia_id ON expediente (dependencia_id);
CREATE INDEX IF NOT EXISTS idx_expediente_subserie_id ON expediente (subserie_id);
CREATE INDEX IF NOT EXISTS idx_expediente_estado_actual ON expediente (estado_actual);
CREATE INDEX IF NOT EXISTS idx_expediente_fecha_apertura ON expediente (fecha_apertura);
CREATE INDEX IF NOT EXISTS idx_historial_expediente_fecha_movimiento ON historial_expediente (fecha_movimiento);
CREATE INDEX IF NOT EXISTS idx_documento_expediente_fecha_registro ON documento_expediente (fecha_registro);

-- Si alguna tabla ya existía, no se altera ni recrea.
-- PostgreSQL puede requerir revisión manual para constraints si el esquema previo ya contenía variantes incompatibles.

