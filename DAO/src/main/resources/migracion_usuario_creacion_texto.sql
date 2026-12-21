-- Ejecutar una sola vez si la auditoría anterior ya creó usuario_creacion como INT.
-- Hacer una copia de seguridad antes de ejecutar: ALTER TABLE realiza commits implícitos.
-- Los ID existentes se convierten al correo actual del usuario correspondiente.

ALTER TABLE USUARIO DROP FOREIGN KEY fk_usuario_creacion;
ALTER TABLE SEGUIMIENTO DROP FOREIGN KEY fk_seguimiento_creacion;
ALTER TABLE DIRECCION_ENVIO DROP FOREIGN KEY fk_direccion_creacion;
ALTER TABLE CATEGORIA DROP FOREIGN KEY fk_categoria_creacion;
ALTER TABLE LIBRO DROP FOREIGN KEY fk_libro_creacion;
ALTER TABLE LIBRO_GUARDADO DROP FOREIGN KEY fk_libro_guardado_creacion;
ALTER TABLE RESENA DROP FOREIGN KEY fk_resena_creacion;
ALTER TABLE METODO_PAGO DROP FOREIGN KEY fk_metodo_creacion;
ALTER TABLE PEDIDO DROP FOREIGN KEY fk_pedido_creacion;
ALTER TABLE ITEM_PEDIDO DROP FOREIGN KEY fk_item_pedido_creacion;
ALTER TABLE PAGO DROP FOREIGN KEY fk_pago_creacion;

ALTER TABLE USUARIO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE SEGUIMIENTO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE DIRECCION_ENVIO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE CATEGORIA MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE LIBRO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE LIBRO_GUARDADO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE RESENA MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE METODO_PAGO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE PEDIDO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE ITEM_PEDIDO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;
ALTER TABLE PAGO MODIFY COLUMN usuario_creacion VARCHAR(254) NULL;

UPDATE USUARIO U INNER JOIN USUARIO C ON U.usuario_creacion = CAST(C.id AS CHAR)
SET U.usuario_creacion = C.email;
UPDATE SEGUIMIENTO S INNER JOIN USUARIO U ON S.usuario_creacion = CAST(U.id AS CHAR)
SET S.usuario_creacion = U.email;
UPDATE DIRECCION_ENVIO D INNER JOIN USUARIO U ON D.usuario_creacion = CAST(U.id AS CHAR)
SET D.usuario_creacion = U.email;
UPDATE CATEGORIA C INNER JOIN USUARIO U ON C.usuario_creacion = CAST(U.id AS CHAR)
SET C.usuario_creacion = U.email;
UPDATE LIBRO L INNER JOIN USUARIO U ON L.usuario_creacion = CAST(U.id AS CHAR)
SET L.usuario_creacion = U.email;
UPDATE LIBRO_GUARDADO LG INNER JOIN USUARIO U ON LG.usuario_creacion = CAST(U.id AS CHAR)
SET LG.usuario_creacion = U.email;
UPDATE RESENA R INNER JOIN USUARIO U ON R.usuario_creacion = CAST(U.id AS CHAR)
SET R.usuario_creacion = U.email;
UPDATE METODO_PAGO M INNER JOIN USUARIO U ON M.usuario_creacion = CAST(U.id AS CHAR)
SET M.usuario_creacion = U.email;
UPDATE PEDIDO P INNER JOIN USUARIO U ON P.usuario_creacion = CAST(U.id AS CHAR)
SET P.usuario_creacion = U.email;
UPDATE ITEM_PEDIDO IP INNER JOIN USUARIO U ON IP.usuario_creacion = CAST(U.id AS CHAR)
SET IP.usuario_creacion = U.email;
UPDATE PAGO P INNER JOIN USUARIO U ON P.usuario_creacion = CAST(U.id AS CHAR)
SET P.usuario_creacion = U.email;
