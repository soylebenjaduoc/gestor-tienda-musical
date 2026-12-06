CREATE DATABASE IF NOT EXISTS arriendos_fusa;
USE arriendos_fusa;

CREATE TABLE cliente (
    rut VARCHAR(15) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE instrumento (
    codigo VARCHAR(10) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    marca VARCHAR(60) NOT NULL,
    modelo VARCHAR(60) NOT NULL,
    anio_fabricacion INT NOT NULL,
    tarifa_base_diaria DOUBLE NOT NULL,
    estado VARCHAR(20) NOT NULL,
    rut_cliente VARCHAR(15) NULL,
    CONSTRAINT fk_instrumento_cliente
        FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
        ON UPDATE CASCADE ON DELETE SET NULL
);

CREATE TABLE instrumento_cuerda (
    codigo_instrumento VARCHAR(10) PRIMARY KEY,
    cantidad_cuerdas INT NOT NULL,
    electroacustico BOOLEAN NOT NULL,
    CONSTRAINT fk_cuerda_instrumento
        FOREIGN KEY (codigo_instrumento) REFERENCES instrumento(codigo)
        ON DELETE CASCADE
);

CREATE TABLE instrumento_viento (
    codigo_instrumento VARCHAR(10) PRIMARY KEY,
    material VARCHAR(20) NOT NULL,
    afinacion VARCHAR(20) NOT NULL,
    CONSTRAINT fk_viento_instrumento
        FOREIGN KEY (codigo_instrumento) REFERENCES instrumento(codigo)
        ON DELETE CASCADE
);

CREATE TABLE instrumento_teclado (
    codigo_instrumento VARCHAR(10) PRIMARY KEY,
    cantidad_teclas INT NOT NULL,
    sensibilidad_tacto BOOLEAN NOT NULL,
    CONSTRAINT fk_teclado_instrumento
        FOREIGN KEY (codigo_instrumento) REFERENCES instrumento(codigo)
        ON DELETE CASCADE
);