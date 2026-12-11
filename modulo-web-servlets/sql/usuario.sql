-- =====================================================================
-- Modulo web de usuarios - Evidencia GA7-220501096-AA2-EV02
-- Tabla usuario del modelo relacional de Reviewly (Guia 6).
-- El script se puede repetir: usa IF NOT EXISTS.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS reviewly
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE reviewly;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(50)  NOT NULL,
    apellido       VARCHAR(50)  NOT NULL,
    correo         VARCHAR(100) NOT NULL,
    contrasena     VARCHAR(255) NOT NULL,
    foto_perfil    VARCHAR(255) DEFAULT NULL,
    fecha_registro DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado         VARCHAR(15)  NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_usuario_correo (correo),
    CONSTRAINT chk_usuario_estado CHECK (estado IN ('Activo', 'Inactivo'))
) ENGINE = InnoDB;
