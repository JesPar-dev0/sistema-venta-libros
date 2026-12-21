-- Ejecutar una sola vez sobre una base creada con el DDL anterior.
-- No ejecutarlo después de recrear las tablas con el DDL actualizado.
-- Si ya se agregó la auditoría con usuario_creacion INT, usar migracion_usuario_creacion_texto.sql.

ALTER TABLE USUARIO
    ADD COLUMN usuario_creacion VARCHAR(254) NULL,
    ADD COLUMN fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE SEGUIMIENTO
    CHANGE COLUMN fecha_inicio fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN usuario_creacion VARCHAR(254) NULL;

ALTER TABLE DIRECCION_ENVIO
    ADD COLUMN usuario_creacion VARCHAR(254) NULL,
    ADD COLUMN fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE CATEGORIA
    ADD COLUMN usuario_creacion VARCHAR(254) NULL,
    ADD COLUMN fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE LIBRO
    ADD COLUMN usuario_creacion VARCHAR(254) NULL,
    ADD COLUMN fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE LIBRO_GUARDADO
    CHANGE COLUMN fecha_agregado fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN usuario_creacion VARCHAR(254) NULL;

ALTER TABLE RESENA
    ADD COLUMN usuario_creacion VARCHAR(254) NULL,
    ADD COLUMN fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE METODO_PAGO
    ADD COLUMN usuario_creacion VARCHAR(254) NULL,
    ADD COLUMN fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE PEDIDO
    ADD COLUMN activo BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN usuario_creacion VARCHAR(254) NULL;

ALTER TABLE ITEM_PEDIDO
    ADD COLUMN usuario_creacion VARCHAR(254) NULL,
    ADD COLUMN fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE PAGO
    ADD COLUMN usuario_creacion VARCHAR(254) NULL,
    ADD COLUMN fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

UPDATE USUARIO SET usuario_creacion = email;
UPDATE SEGUIMIENTO S INNER JOIN USUARIO U ON S.id_seguidor = U.id
SET S.usuario_creacion = U.email;
UPDATE DIRECCION_ENVIO D INNER JOIN USUARIO U ON D.id_usuario = U.id
SET D.usuario_creacion = U.email;
UPDATE LIBRO_GUARDADO LG INNER JOIN USUARIO U ON LG.id_usuario = U.id
SET LG.usuario_creacion = U.email;
UPDATE RESENA R INNER JOIN USUARIO U ON R.id_usuario = U.id
SET R.usuario_creacion = U.email, R.fecha_creacion = R.fecha;
UPDATE METODO_PAGO M INNER JOIN USUARIO U ON M.id_usuario = U.id
SET M.usuario_creacion = U.email;
UPDATE PEDIDO P INNER JOIN USUARIO U ON P.id_usuario = U.id
SET P.usuario_creacion = U.email;
UPDATE ITEM_PEDIDO IP INNER JOIN PEDIDO P ON IP.id_pedido = P.id
SET IP.usuario_creacion = P.usuario_creacion, IP.fecha_creacion = P.fecha_creacion;
UPDATE PAGO P INNER JOIN PEDIDO PE ON P.id_pedido = PE.id
SET P.usuario_creacion = PE.usuario_creacion, P.fecha_creacion = P.fecha_pago;
