SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS autofix
  CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;

USE autofix;

-- =============================================================
-- Dos tablas independientes (sin tabla vehiculo y sin JOIN).
-- Cada una guarda los datos comunes + sus datos propios.
-- =============================================================

-- =============================================
-- TABLA AUTO
-- =============================================
CREATE TABLE IF NOT EXISTS auto (
    id                INT          NOT NULL AUTO_INCREMENT,
    marca             VARCHAR(60)  NOT NULL,
    anio_fabricacion  INT          NOT NULL,
    kilometraje       INT          NOT NULL,
    modelo            VARCHAR(60)  NOT NULL,
    garantia_vigente  BOOLEAN      NOT NULL DEFAULT FALSE,
    garantia_activa   BOOLEAN      NOT NULL DEFAULT FALSE,

    PRIMARY KEY (id),

    CONSTRAINT chk_auto_marca  CHECK (CHAR_LENGTH(TRIM(marca)) > 0),
    CONSTRAINT chk_auto_anio   CHECK (anio_fabricacion BETWEEN 1990 AND 2026),
    CONSTRAINT chk_auto_km     CHECK (kilometraje > 0),
    CONSTRAINT chk_auto_modelo CHECK (CHAR_LENGTH(TRIM(modelo)) > 0)
) ENGINE = InnoDB;

-- =============================================
-- TABLA FURGON
-- =============================================
CREATE TABLE IF NOT EXISTS furgon (
    id                INT           NOT NULL AUTO_INCREMENT,
    marca             VARCHAR(60)   NOT NULL,
    anio_fabricacion  INT           NOT NULL,
    kilometraje       INT           NOT NULL,
    capacidad_ton     DECIMAL(5,2)  NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT chk_furgon_marca     CHECK (CHAR_LENGTH(TRIM(marca)) > 0),
    CONSTRAINT chk_furgon_anio      CHECK (anio_fabricacion BETWEEN 1990 AND 2026),
    CONSTRAINT chk_furgon_km        CHECK (kilometraje > 0),
    CONSTRAINT chk_furgon_capacidad CHECK (capacidad_ton > 0)
) ENGINE = InnoDB;

-- =============================================
-- Usuario de la aplicación (mínimo privilegio: solo CRUD sobre autofix)
-- La app NO se conecta como root.
-- =============================================
CREATE USER IF NOT EXISTS 'autofix_app'@'%' IDENTIFIED BY 'AutofixApp2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON autofix.* TO 'autofix_app'@'%';
FLUSH PRIVILEGES;
