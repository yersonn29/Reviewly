-- Esquema de la base de datos Reviewly (sin datos)
-- Evidencia GA7-220501096-AA3-EV01 - API REST del proyecto
-- Corresponde al modelo relacional elaborado en la Guia 6.
-- Se incluye para poder reconstruir las tablas que consume la API.

CREATE DATABASE IF NOT EXISTS reviewly
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE reviewly;

-- Categorias que agrupan productos y lugares.
CREATE TABLE IF NOT EXISTS categoria (
    id_categoria INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(60)  NOT NULL,
    descripcion  VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (id_categoria),
    UNIQUE KEY uq_categoria_nombre (nombre)
) ENGINE = InnoDB;

-- Usuarios registrados en la plataforma.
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

-- Productos que reciben resenas y calificaciones.
CREATE TABLE IF NOT EXISTS producto (
    id_producto    INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100)  NOT NULL,
    precio         DECIMAL(10,2) NOT NULL,
    marca          VARCHAR(60)   DEFAULT NULL,
    imagen         VARCHAR(255)  DEFAULT NULL,
    fecha_registro DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_categoria   INT UNSIGNED  NOT NULL,
    PRIMARY KEY (id_producto),
    KEY fk_producto_categoria (id_categoria),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria),
    CONSTRAINT chk_producto_precio CHECK (precio >= 0)
) ENGINE = InnoDB;

-- Lugares (restaurantes, tiendas, sitios) que tambien reciben resenas.
CREATE TABLE IF NOT EXISTS lugar (
    id_lugar     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(100) NOT NULL,
    direccion    VARCHAR(150) NOT NULL,
    ciudad       VARCHAR(60)  NOT NULL,
    descripcion  TEXT,
    imagen       VARCHAR(255) DEFAULT NULL,
    id_categoria INT UNSIGNED NOT NULL,
    PRIMARY KEY (id_lugar),
    KEY fk_lugar_categoria (id_categoria),
    CONSTRAINT fk_lugar_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria)
) ENGINE = InnoDB;

-- Resenas publicadas sobre un producto o sobre un lugar.
CREATE TABLE IF NOT EXISTS resena (
    id_resena         INT UNSIGNED NOT NULL AUTO_INCREMENT,
    titulo            VARCHAR(100) NOT NULL,
    comentario        TEXT         NOT NULL,
    fecha_publicacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_usuario        INT UNSIGNED NOT NULL,
    id_lugar          INT UNSIGNED DEFAULT NULL,
    id_producto       INT UNSIGNED DEFAULT NULL,
    PRIMARY KEY (id_resena),
    KEY fk_resena_usuario (id_usuario),
    KEY fk_resena_lugar (id_lugar),
    KEY fk_resena_producto (id_producto),
    CONSTRAINT fk_resena_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT fk_resena_lugar FOREIGN KEY (id_lugar) REFERENCES lugar (id_lugar),
    CONSTRAINT fk_resena_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto),
    CONSTRAINT chk_resena_destino CHECK (
        (id_lugar IS NOT NULL AND id_producto IS NULL) OR
        (id_lugar IS NULL AND id_producto IS NOT NULL))
) ENGINE = InnoDB;

-- Calificaciones de 1 a 5 estrellas.
CREATE TABLE IF NOT EXISTS calificacion (
    id_calificacion    INT UNSIGNED NOT NULL AUTO_INCREMENT,
    puntuacion         TINYINT UNSIGNED NOT NULL,
    fecha_calificacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_usuario         INT UNSIGNED NOT NULL,
    id_lugar           INT UNSIGNED DEFAULT NULL,
    id_producto        INT UNSIGNED DEFAULT NULL,
    PRIMARY KEY (id_calificacion),
    UNIQUE KEY uq_calificacion_usuario_lugar (id_usuario, id_lugar),
    UNIQUE KEY uq_calificacion_usuario_producto (id_usuario, id_producto),
    KEY fk_calificacion_lugar (id_lugar),
    KEY fk_calificacion_producto (id_producto),
    CONSTRAINT fk_calificacion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT fk_calificacion_lugar FOREIGN KEY (id_lugar) REFERENCES lugar (id_lugar),
    CONSTRAINT fk_calificacion_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto),
    CONSTRAINT chk_calificacion_destino CHECK (
        (id_lugar IS NOT NULL AND id_producto IS NULL) OR
        (id_lugar IS NULL AND id_producto IS NOT NULL)),
    CONSTRAINT chk_calificacion_puntuacion CHECK (puntuacion BETWEEN 1 AND 5)
) ENGINE = InnoDB;

-- Comentarios que responden a una resena.
CREATE TABLE IF NOT EXISTS comentario (
    id_comentario     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    contenido         TEXT         NOT NULL,
    fecha_publicacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_usuario        INT UNSIGNED NOT NULL,
    id_resena         INT UNSIGNED NOT NULL,
    PRIMARY KEY (id_comentario),
    KEY fk_comentario_usuario (id_usuario),
    KEY fk_comentario_resena (id_resena),
    CONSTRAINT fk_comentario_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT fk_comentario_resena FOREIGN KEY (id_resena) REFERENCES resena (id_resena) ON DELETE CASCADE
) ENGINE = InnoDB;

-- Rol administrativo asociado a un usuario.
CREATE TABLE IF NOT EXISTS administrador (
    id_administrador  INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_usuario        INT UNSIGNED NOT NULL,
    cargo             VARCHAR(50)  NOT NULL,
    permisos          VARCHAR(255) DEFAULT NULL,
    fecha_asignacion  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_administrador),
    UNIQUE KEY uq_administrador_usuario (id_usuario),
    CONSTRAINT fk_administrador_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB;
