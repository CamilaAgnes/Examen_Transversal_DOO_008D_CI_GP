DROP DATABASE IF EXISTS tecnorescate;
CREATE DATABASE tecnorescate;
USE tecnorescate;

CREATE TABLE tipo_recuperacion (
    id_tipo INT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);
INSERT INTO tipo_recuperacion VALUES (1, 'RecuperacionDisco'), (2, 'RecuperacionMemoria');

CREATE TABLE solicitante (
    codigo VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL
);

CREATE TABLE orden_recuperacion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_tipo INT NOT NULL,
    codigo VARCHAR(8) NOT NULL UNIQUE,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_equipos INT NOT NULL CHECK (cantidad_equipos BETWEEN 1 AND 100),
    estado VARCHAR(15) NOT NULL,
    codigo_solicitante VARCHAR(8) NOT NULL,
    CONSTRAINT fk_orden_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_recuperacion(id_tipo),
    CONSTRAINT fk_orden_solicitante FOREIGN KEY (codigo_solicitante) REFERENCES solicitante(codigo)
);

CREATE TABLE recuperacion_disco (
    id_orden INT PRIMARY KEY,
    gigabytes INT NOT NULL CHECK (gigabytes BETWEEN 1 AND 500),
    prioridad VARCHAR(10) NOT NULL,
    CONSTRAINT fk_disco_orden FOREIGN KEY (id_orden) REFERENCES orden_recuperacion(id) ON DELETE CASCADE
);

CREATE TABLE recuperacion_memoria (
    id_orden INT PRIMARY KEY,
    medio VARCHAR(5) NOT NULL,
    entrega VARCHAR(15) NOT NULL,
    CONSTRAINT fk_memoria_orden FOREIGN KEY (id_orden) REFERENCES orden_recuperacion(id) ON DELETE CASCADE
);

INSERT INTO solicitante VALUES
    ('ENT-0001', 'Rosa Fuentes', 'rosa@correo.cl'),
    ('ENT-0002', 'Tomas Herrera', 'tomas@correo.cl');

INSERT INTO orden_recuperacion (id_tipo, codigo, descripcion, cantidad_equipos, estado, codigo_solicitante) VALUES
    (1, 'REC-0001', 'Disco duro danado', 2, 'Pendiente', 'ENT-0001'),
    (2, 'REC-0002', 'Fotos borradas de SD', 3, 'En proceso', 'ENT-0001');

INSERT INTO recuperacion_disco VALUES (1, 10, 'Urgente');
INSERT INTO recuperacion_memoria VALUES (2, 'SD', 'Copia fisica');
