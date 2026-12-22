CREATE TABLE usuario (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre_completo VARCHAR(150) NOT NULL,
    correo          VARCHAR(254) NOT NULL,
    identificacion  VARCHAR(50)  NOT NULL,
    password_hash   VARCHAR(100) NOT NULL,
    rol             VARCHAR(20)  NOT NULL CHECK (rol IN ('ESTUDIANTE', 'PROFESOR')),
    activo          BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha_creacion  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    fecha_baja      TIMESTAMPTZ,
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT uq_usuario_identificacion UNIQUE (identificacion)
);

CREATE TABLE codigo_verificacion (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id     UUID        NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    codigo_hash    VARCHAR(100) NOT NULL,
    expira_en      TIMESTAMPTZ NOT NULL,
    usado          BOOLEAN     NOT NULL DEFAULT FALSE,
    intentos       INT         NOT NULL DEFAULT 0,
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_codigo_usuario ON codigo_verificacion(usuario_id);