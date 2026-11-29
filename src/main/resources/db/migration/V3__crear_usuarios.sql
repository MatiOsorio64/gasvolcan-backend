-- Gas El Volcán - Sprint 2: usuarios para la autenticación JWT.
-- La contraseña se guarda cifrada con BCrypt (nunca en texto plano).

CREATE TABLE usuarios (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(80)  NOT NULL,
    correo     VARCHAR(100) NOT NULL,
    contrasena VARCHAR(100) NOT NULL,                  -- hash BCrypt
    rol        VARCHAR(10)  NOT NULL DEFAULT 'CLIENTE',
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuarios_correo (correo),
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('ADMIN', 'CLIENTE'))
);
