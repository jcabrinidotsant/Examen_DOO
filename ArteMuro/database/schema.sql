CREATE DATABASE IF NOT EXISTS ARTEMURO
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE ARTEMURO;

DROP TABLE IF EXISTS VINILO;
DROP TABLE IF EXISTS PINTURA;
DROP TABLE IF EXISTS ORDEN_DECORACION;
DROP TABLE IF EXISTS CLIENTE;

CREATE TABLE CLIENTE (
                         CODIGO VARCHAR(10) PRIMARY KEY,
                         NOMBRE VARCHAR(100) NOT NULL,
                         CORREO VARCHAR(120) NOT NULL UNIQUE,
                         CONSTRAINT CK_CLIENTE_CODIGO CHECK (CODIGO REGEXP '^ENT-[0-9]{4}$')
    ) ENGINE=INNODB;

CREATE TABLE ORDEN_DECORACION (
                                  CODIGO VARCHAR(10) PRIMARY KEY,
                                  TIPO VARCHAR(20) NOT NULL,
                                  DESCRIPCION VARCHAR(250) NOT NULL,
                                  CANTIDAD_SECTORES INT NOT NULL,
                                  ESTADO VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
                                  CLIENTE_CODIGO VARCHAR(10) NOT NULL,
                                  CONSTRAINT FK_ORDEN_CLIENTE FOREIGN KEY (CLIENTE_CODIGO) REFERENCES CLIENTE(CODIGO),
                                  CONSTRAINT CK_ORDEN_CODIGO CHECK (CODIGO REGEXP '^MUR-[0-9]{4}$'),
    CONSTRAINT CK_ORDEN_TIPO CHECK (TIPO IN ('PINTURA', 'VINILO')),
    CONSTRAINT CK_ORDEN_SECTORES CHECK (CANTIDAD_SECTORES BETWEEN 1 AND 100),
    CONSTRAINT CK_ORDEN_ESTADO CHECK (ESTADO IN ('Pendiente', 'En proceso', 'Finalizada'))
) ENGINE=INNODB;

CREATE TABLE PINTURA (
                         ORDEN_CODIGO VARCHAR(10) PRIMARY KEY,
                         METROS_CUADRADOS INT NOT NULL,
                         SUPERFICIE VARCHAR(10) NOT NULL,
                         CONSTRAINT FK_PINTURA_ORDEN FOREIGN KEY (ORDEN_CODIGO) REFERENCES ORDEN_DECORACION(CODIGO) ON DELETE CASCADE,
                         CONSTRAINT CK_PINTURA_M2 CHECK (METROS_CUADRADOS BETWEEN 1 AND 500),
                         CONSTRAINT CK_PINTURA_SUPERFICIE CHECK (SUPERFICIE IN ('lisa', 'rugosa'))
) ENGINE=INNODB;

CREATE TABLE VINILO (
                        ORDEN_CODIGO VARCHAR(10) PRIMARY KEY,
                        MATERIAL VARCHAR(20) NOT NULL,
                        ACABADO VARCHAR(20) NOT NULL,
                        CONSTRAINT FK_VINILO_ORDEN FOREIGN KEY (ORDEN_CODIGO) REFERENCES ORDEN_DECORACION(CODIGO) ON DELETE CASCADE,
                        CONSTRAINT CK_VINILO_MATERIAL CHECK (MATERIAL IN ('papel', 'PVC')),
                        CONSTRAINT CK_VINILO_ACABADO CHECK (ACABADO IN ('mate', 'brillante'))
) ENGINE=INNODB;

INSERT INTO CLIENTE (CODIGO, NOMBRE, CORREO) VALUES
                                                 ('ENT-0001', 'Constructora Horizonte S.A.', 'contacto@horizonte.cl'),
                                                 ('ENT-0002', 'Estudio Arquitectura Norte', 'proyectos@arqnorte.cl'),
                                                 ('ENT-0003', 'Inmobiliaria Costa Azul Ltda.', 'administracion@costaazul.cl'),
                                                 ('ENT-0004', 'Diseño Interior Austral SpA', 'contacto@disenoaustral.cl');

INSERT INTO ORDEN_DECORACION (CODIGO, TIPO, DESCRIPCION, CANTIDAD_SECTORES, ESTADO, CLIENTE_CODIGO) VALUES
                                                                                                        ('MUR-0001', 'PINTURA', 'Mural pared entrada', 2, 'Pendiente', 'ENT-0001'),
                                                                                                        ('MUR-0002', 'VINILO', 'Logo corporativo fachada', 3, 'En proceso', 'ENT-0002'),
                                                                                                        ('MUR-0003', 'PINTURA', 'Mural sala principal', 1, 'Finalizada', 'ENT-0003'),
                                                                                                        ('MUR-0004', 'VINILO', 'Logo en vidrio local', 3, 'Pendiente', 'ENT-0001'),
                                                                                                        ('MUR-0005', 'VINILO', 'Vinilo pared caja', 2, 'En proceso', 'ENT-0002'),
                                                                                                        ('MUR-0006', 'VINILO', 'Gráfica pasillo oficina', 5, 'Finalizada', 'ENT-0003'),
                                                                                                        ('MUR-0007', 'PINTURA', 'Mural fachada lateral', 3, 'Pendiente', 'ENT-0004'),
                                                                                                        ('MUR-0008', 'PINTURA', 'Pintura sala de reuniones', 2, 'En proceso', 'ENT-0001'),
                                                                                                        ('MUR-0009', 'VINILO', 'Señalética recepción', 4, 'Finalizada', 'ENT-0004');
INSERT INTO PINTURA (ORDEN_CODIGO, METROS_CUADRADOS, SUPERFICIE) VALUES
                                                                     ('MUR-0001', 12, 'lisa'),
                                                                     ('MUR-0003', 50, 'lisa'),
                                                                     ('MUR-0007', 120, 'rugosa'),
                                                                     ('MUR-0008', 42, 'lisa');

INSERT INTO VINILO (ORDEN_CODIGO, MATERIAL, ACABADO) VALUES
                                                         ('MUR-0002', 'PVC', 'brillante'),
                                                         ('MUR-0004', 'PVC', 'mate'),
                                                         ('MUR-0005', 'papel', 'brillante'),
                                                         ('MUR-0006', 'PVC', 'brillante'),
                                                         ('MUR-0009', 'PVC', 'mate');