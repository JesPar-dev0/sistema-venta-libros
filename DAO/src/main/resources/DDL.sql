SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS PAGO;
DROP TABLE IF EXISTS ITEM_PEDIDO;
DROP TABLE IF EXISTS PEDIDO;
DROP TABLE IF EXISTS METODO_PAGO;
DROP TABLE IF EXISTS RESENA;
DROP TABLE IF EXISTS LIBRO_GUARDADO;
DROP TABLE IF EXISTS LIBRO;
DROP TABLE IF EXISTS CATEGORIA;
DROP TABLE IF EXISTS DIRECCION_ENVIO;
DROP TABLE IF EXISTS SEGUIMIENTO;
DROP TABLE IF EXISTS USUARIO;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE USUARIO (
    id INT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    contrasenia VARCHAR(255) NOT NULL COMMENT 'Guardar solamente el hash de la contrasenia',
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(150) NOT NULL,
    fecha_nacimiento DATETIME NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    rol ENUM('ADMIN', 'CLIENTE') NOT NULL DEFAULT 'CLIENTE',
    tiempo_total BIGINT NOT NULL DEFAULT 0 COMMENT 'Tiempo acumulado en la app, en segundos',
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email),
    CONSTRAINT ck_usuario_tiempo_total CHECK (tiempo_total >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE SEGUIMIENTO (
    id INT NOT NULL AUTO_INCREMENT,
    id_seguidor INT NOT NULL,
    id_seguido INT NOT NULL,
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_seguimiento_usuarios (id_seguidor, id_seguido),
    KEY idx_seguimiento_seguido (id_seguido, fecha_creacion),
    CONSTRAINT fk_seguimiento_seguidor FOREIGN KEY (id_seguidor)
        REFERENCES USUARIO (id) ON DELETE RESTRICT,
    CONSTRAINT fk_seguimiento_seguido FOREIGN KEY (id_seguido)
        REFERENCES USUARIO (id) ON DELETE RESTRICT,
    CONSTRAINT ck_seguimiento_distinto CHECK (id_seguidor <> id_seguido)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE DIRECCION_ENVIO (
    id INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    calle VARCHAR(255) NOT NULL,
    distrito VARCHAR(100) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    referencia VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_direccion_usuario (id_usuario),
    CONSTRAINT fk_direccion_usuario FOREIGN KEY (id_usuario)
        REFERENCES USUARIO (id) ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE CATEGORIA (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categoria_nombre (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE LIBRO (
    id INT NOT NULL AUTO_INCREMENT,
    id_categoria INT NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(200) NOT NULL,
    isbn VARCHAR(20) NOT NULL,
    sinopsis TEXT NOT NULL,
    editorial VARCHAR(150) NOT NULL,
    proveedor VARCHAR(150) NULL,
    anio_edicion INT NOT NULL DEFAULT 0,
    numero_paginas INT NOT NULL DEFAULT 0,
    peso DECIMAL(10, 3) NULL DEFAULT 0.000,
    alto DECIMAL(10, 2) NULL DEFAULT 0.00,
    ancho DECIMAL(10, 2) NULL DEFAULT 0.00,
    saga VARCHAR(150) NULL,
    numero_tomo INT NULL DEFAULT 1,
    precio_base DECIMAL(12, 2) NOT NULL,
    stock_fisico INT NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_libro_isbn (isbn),
    KEY idx_libro_categoria (id_categoria),
    KEY idx_libro_titulo (titulo),
    KEY idx_libro_autor (autor),
    KEY idx_libro_precio (precio_base),
    CONSTRAINT fk_libro_categoria FOREIGN KEY (id_categoria)
        REFERENCES CATEGORIA (id) ON DELETE RESTRICT,
    CONSTRAINT ck_libro_stock CHECK (stock_fisico >= 0),
    CONSTRAINT ck_libro_precio CHECK (precio_base > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE LIBRO_GUARDADO (
    id INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    id_libro INT NOT NULL,
    tipo_lista ENUM('DESEADO', 'FAVORITO') NOT NULL,
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_libro_guardado_usuario_libro_tipo (id_usuario, id_libro, tipo_lista),
    KEY idx_libro_guardado_usuario_tipo (id_usuario, tipo_lista, fecha_creacion),
    KEY idx_libro_guardado_libro (id_libro),
    CONSTRAINT fk_libro_guardado_usuario FOREIGN KEY (id_usuario)
        REFERENCES USUARIO (id) ON DELETE RESTRICT,
    CONSTRAINT fk_libro_guardado_libro FOREIGN KEY (id_libro)
        REFERENCES LIBRO (id) ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE RESENA (
    id INT NOT NULL AUTO_INCREMENT,
    puntuacion TINYINT NOT NULL,
    comentario TEXT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_libro INT NOT NULL,
    id_usuario INT NOT NULL,
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY (id_libro, id_usuario),
    KEY idx_resena_usuario (id_usuario),
    CONSTRAINT fk_resena_libro FOREIGN KEY (id_libro)
        REFERENCES LIBRO (id) ON DELETE RESTRICT,
    CONSTRAINT fk_resena_usuario FOREIGN KEY (id_usuario)
        REFERENCES USUARIO (id) ON DELETE RESTRICT,
    CONSTRAINT ck_resena_puntuacion CHECK (puntuacion BETWEEN 1 AND 5)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE METODO_PAGO (
    id INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    titular VARCHAR(150) NOT NULL,
    proveedor VARCHAR(100) NOT NULL,
    alias VARCHAR(100) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    tipo_metodo ENUM('TARJETA_BANCARIA', 'BILLETERA_DIGITAL') NOT NULL,
    numero_tarjeta_enmascarado VARCHAR(30) NULL COMMENT 'Solo TARJETA_BANCARIA',
    fecha_vencimiento DATE NULL COMMENT 'Solo TARJETA_BANCARIA',
    tipo_tarjeta ENUM('CREDITO', 'DEBITO') NULL COMMENT 'Solo TARJETA_BANCARIA',
    numero_telefono_enmascarado VARCHAR(30) NULL COMMENT 'Solo BILLETERA_DIGITAL',
    plan_activo BOOLEAN NULL COMMENT 'Solo BILLETERA_DIGITAL',
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_metodo_usuario_activo (id_usuario, activo),
    CONSTRAINT fk_metodo_usuario FOREIGN KEY (id_usuario)
        REFERENCES USUARIO (id) ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE PEDIDO (
    id INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    total DECIMAL(14, 2) NOT NULL DEFAULT 0.00,
    cantidad_items INT NOT NULL DEFAULT 0,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_direccion_envio INT NOT NULL,
    estado ENUM('EN_ALMACEN', 'EN_CAMINO', 'ENTREGADO')
        NOT NULL DEFAULT 'EN_ALMACEN',
    codigo_seguimiento VARCHAR(100) NOT NULL,
    fecha_entrega_estimada DATETIME NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    usuario_creacion VARCHAR(254) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pedido_seguimiento (codigo_seguimiento),
    KEY idx_pedido_usuario_fecha (id_usuario),
    KEY idx_pedido_direccion (id_direccion_envio),
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (id_usuario)
        REFERENCES USUARIO (id) ON DELETE RESTRICT,
    CONSTRAINT fk_pedido_direccion FOREIGN KEY (id_direccion_envio)
        REFERENCES DIRECCION_ENVIO (id) ON DELETE RESTRICT,
    CONSTRAINT ck_pedido_total CHECK (total >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE ITEM_PEDIDO (
    id INT NOT NULL AUTO_INCREMENT,
    id_pedido INT NOT NULL,
    id_libro INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12, 2) NOT NULL,
    sub_total DECIMAL(14, 2) NOT NULL,
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_item_pedido (id_pedido),
    KEY idx_item_pedido_libro (id_libro),
    CONSTRAINT fk_item_pedido FOREIGN KEY (id_pedido)
        REFERENCES PEDIDO (id) ON DELETE RESTRICT,
    CONSTRAINT fk_item_pedido_libro FOREIGN KEY (id_libro)
        REFERENCES LIBRO (id) ON DELETE RESTRICT,
    CONSTRAINT ck_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_sub_total CHECK (sub_total >= 0),
    CONSTRAINT ck_precio_unitario CHECK (precio_unitario >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE PAGO (
    id INT NOT NULL AUTO_INCREMENT,
    id_pedido INT NOT NULL,
    id_metodo_pago INT NOT NULL,
    monto DECIMAL(14, 2) NOT NULL,
    transaccion_id VARCHAR(100) NOT NULL,
    fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion VARCHAR(254) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pago_pedido (id_pedido),
    UNIQUE KEY uk_pago_transaccion (transaccion_id),
    KEY idx_pago_metodo (id_metodo_pago),
    CONSTRAINT fk_pago_pedido FOREIGN KEY (id_pedido)
        REFERENCES PEDIDO (id) ON DELETE RESTRICT,
    CONSTRAINT fk_pago_metodo FOREIGN KEY (id_metodo_pago)
        REFERENCES METODO_PAGO (id) ON DELETE RESTRICT,
    CONSTRAINT ck_monto CHECK (monto > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
