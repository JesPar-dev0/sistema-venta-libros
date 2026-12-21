-- Datos de prueba para validar el funcionamiento del BookShop.
-- El orden respeta dependencias de clave foránea.

INSERT INTO USUARIO (
    email,
    contrasenia,
    nombre,
    apellidos,
    fecha_nacimiento,
    activo,
    rol,
    tiempo_total
) VALUES
    ('ana@mail.com', 'hash_ana', 'Ana', 'García', '1995-04-15 10:30:00', TRUE, 'CLIENTE', 0),
    ('leo@mail.com', 'hash_leo', 'Leonardo', 'Pérez', '1992-11-02 08:15:00', TRUE, 'CLIENTE', 0),
    ('marta@mail.com', 'hash_marta', 'Marta', 'Lopez', '1990-09-18 07:45:00', TRUE, 'CLIENTE', 0),
    ('carlos@mail.com', 'hash_carlos', 'Carlos', 'Vargas', '1987-06-09 13:20:00', TRUE, 'CLIENTE', 0),
    ('admin@mail.com', 'hash_admin', 'Admin', 'Sistema', '1988-01-20 12:00:00', TRUE, 'ADMIN', 0),
    ('sofia@mail.com', 'hash_sofia', 'Sofía', 'Torres', '1998-12-11 09:10:00', TRUE, 'CLIENTE', 0),
    ('diego@mail.com', 'hash_diego', 'Diego', 'Castro', '1991-03-22 15:00:00', TRUE, 'CLIENTE', 0),
    ('lucia@mail.com', 'hash_lucia', 'Lucía', 'Ramírez', '1989-08-30 18:25:00', TRUE, 'CLIENTE', 0);

INSERT INTO DIRECCION_ENVIO (
    id_usuario,
    calle,
    distrito,
    ciudad,
    referencia,
    activo
) VALUES
    (1, 'Av. Los Álamos 123', 'San Isidro', 'Lima', 'Frente al parque', TRUE),
    (2, 'Jr. Las Flores 456', 'Miraflores', 'Lima', 'Esquina con la iglesia', TRUE),
    (1, 'Calle Falsa 789', 'La Victoria', 'Lima', 'Casa color azul', TRUE),
    (3, 'Pasaje Chinchaypujio 12', 'Surco', 'Lima', 'Entre dos locales', TRUE),
    (4, 'Urb. Santa Rosa 77', 'La Molina', 'Lima', 'Portón negro', TRUE),
    (5, 'Av. Brasil 230', 'San Miguel', 'Lima', 'A una cuadra del mercado', TRUE),
    (6, 'Calle 8 de Octubre 14', 'Arequipa', 'Arequipa', 'Cerca al centro', TRUE),
    (7, 'Jr. de la Unión 88', 'Cusco', 'Cusco', 'Bajo el banco', TRUE),
    (8, 'Urbanización El Bosque 45', 'Trujillo', 'La Libertad', 'Lado de la escuela', TRUE);

INSERT INTO CATEGORIA (
    nombre,
    descripcion,
    activo
) VALUES
    ('Ficción', 'Libros de narrativa y aventura', TRUE),
    ('Tecnología', 'Publicaciones técnicas y de programación', TRUE),
    ('Historia', 'Obras sobre hechos y personajes históricos', TRUE),
    ('Ciencia', 'Material científico y divulgativo', TRUE),
    ('Negocios', 'Libros de estrategia y administración', TRUE),
    ('Autoayuda', 'Temas personales, salud mental y productividad', TRUE),
    ('Fantasia', 'Novelas de mundos imaginarios y magia', TRUE),
    ('Biografía', 'Historias reales de personas relevantes', TRUE);

INSERT INTO LIBRO (
    id_categoria,
    titulo,
    autor,
    isbn,
    sinopsis,
    editorial,
    proveedor,
    anio_edicion,
    numero_paginas,
    peso,
    alto,
    ancho,
    saga,
    numero_tomo,
    precio_base,
    stock_fisico,
    activo
) VALUES
    (1, 'El Principito', 'Antoine de Saint-Exupéry', '9789876123456', 'Un cuento clásico sobre amistad y misterio.', 'Editorial Luna', 'Distribuidora Norte', 2019, 96, 0.200, 15.00, 10.50, NULL, NULL, 35.00, 20, TRUE),
    (2, 'Clean Code', 'Robert C. Martin', '9780132350884', 'Guía para escribir software mantenible y legible.', 'Pearson', 'Editorial Tec', 2022, 464, 0.650, 23.00, 17.50, NULL, NULL, 120.00, 12, TRUE),
    (3, 'La Guerra del Fin del Mundo', 'Mario Vargas Llosa', '9788420461234', 'Una novela histórica de gran profundidad política y humana.', 'Alfaguara', 'Distribuidora Sur', 2021, 640, 0.900, 24.00, 18.00, 'Historia Moderna', 1, 85.00, 8, TRUE),
    (4, 'A Brief History of Time', 'Stephen Hawking', '9780553380163', 'Introducción a conceptos clave del universo y la cosmología.', 'Bantam', 'Editorial Ciencia', 2020, 256, 0.420, 20.50, 14.00, NULL, NULL, 70.00, 15, TRUE),
    (5, 'El Método Lean Startup', 'Eric Ries', '9780307887894', 'Cómo validar ideas de negocio y construir productos con menos riesgo.', 'Random House', 'Editorial Emprende', 2023, 320, 0.520, 21.00, 15.00, NULL, NULL, 95.00, 18, TRUE),
    (6, 'Atomic Habits', 'James Clear', '9780735211292', 'Cambios pequeños que llevan a resultados grandes.', 'Avery', 'Editorial Progreso', 2022, 320, 0.500, 20.00, 14.50, NULL, NULL, 68.00, 25, TRUE),
    (7, 'El Hobbit', 'J.R.R. Tolkien', '9788445007603', 'Una aventura épica repleta de magia, peligros y valor.', 'Minotauro', 'Editorial Fantasía', 2018, 310, 0.600, 22.00, 15.80, 'Terra Media', 1, 60.00, 16, TRUE),
    (8, 'Steve Jobs', 'Walter Isaacson', '9781451648539', 'Biografía de una de las grandes figuras de la tecnología moderna.', 'Simon & Schuster', 'Editorial Vida', 2021, 656, 0.950, 24.50, 17.50, NULL, NULL, 90.00, 10, TRUE),
    (2, 'JavaScript: The Good Parts', 'Douglas Crockford', '9780596517748', 'Un enfoque práctico para aprovechar bien el lenguaje JavaScript.', 'O’Reilly', 'Editorial JS', 2024, 172, 0.350, 18.50, 12.00, NULL, NULL, 58.00, 14, TRUE),
    (1, '1984', 'George Orwell', '9780451524935', 'Una distopía catastrófica sobre vigilancia y pérdida de libertad.', 'Harvill Secker', 'Editorial Distopia', 2020, 224, 0.390, 19.00, 13.00, NULL, NULL, 42.00, 30, TRUE),
    (6, 'El Poder del Ahora', 'Eckhart Tolle', '9788408044220', 'Una reflexión profunda sobre la presencia y la calma interior.', 'Gaia', 'Editorial Zen', 2019, 224, 0.420, 18.00, 12.50, NULL, NULL, 55.00, 22, TRUE),
    (5, 'The Lean Product Playbook', 'Dan Olsen', '9781119564060', 'Cómo diseñar productos con validación y métricas reales.', 'Wiley', 'Editorial Startup', 2024, 336, 0.540, 22.00, 16.00, NULL, NULL, 110.00, 11, TRUE);

INSERT INTO RESENA (
    puntuacion,
    comentario,
    fecha,
    id_libro,
    id_usuario
) VALUES
    (5, 'Excelente lectura y muy inspiradora.', '2025-01-10 09:00:00', 1, 1),
    (4, 'Muy útil para mejorar prácticas de programación.', '2025-02-12 12:30:00', 2, 2),
    (5, 'Interesante, bien documentado y claro.', '2025-03-20 16:15:00', 4, 1),
    (4, 'Me ayudó bastante a ordenar hábitos.', '2025-01-25 18:50:00', 6, 3),
    (5, 'Impresionante novela histórica.', '2025-04-02 08:20:00', 3, 4),
    (3, 'Buen mundo, pero me hubiera gustado más detalle.', '2025-04-18 14:30:00', 7, 6),
    (5, 'Una obra muy recomendada para emprendedores.', '2025-03-05 10:10:00', 5, 8),
    (4, 'Valiosa mirada sobre liderazgo y productos.', '2025-05-01 09:15:00', 11, 1),
    (5, 'Un clásico que siempre vale la pena leer.', '2025-05-07 11:40:00', 9, 2),
    (4, 'Muy buena introducción a la física moderna.', '2025-02-18 16:00:00', 4, 7),
    (5, 'Me encantó la forma de explicar conceptos complejos.', '2025-03-28 12:00:00', 4, 6),
    (4, 'Muy práctico y claro para aplicarlo al día a día.', '2025-04-22 19:00:00', 6, 5);

INSERT INTO METODO_PAGO (
    id_usuario,
    titular,
    proveedor,
    alias,
    activo,
    tipo_metodo,
    numero_tarjeta_enmascarado,
    fecha_vencimiento,
    tipo_tarjeta,
    numero_telefono_enmascarado,
    plan_activo
) VALUES
    (1, 'Ana García', 'Visa', 'ana-visa', TRUE, 'TARJETA_BANCARIA', '**** **** **** 4581', '2028-12-31', 'DEBITO', NULL, NULL),
    (2, 'Leonardo Pérez', 'Yape', 'leo-yape', TRUE, 'BILLETERA_DIGITAL', NULL, NULL, NULL, '**** 9876', TRUE),
    (1, 'Ana García', 'Mastercard', 'ana-master', TRUE, 'TARJETA_BANCARIA', '**** **** **** 2214', '2029-05-20', 'CREDITO', NULL, NULL),
    (3, 'Marta Lopez', 'Visa', 'marta-visa', TRUE, 'TARJETA_BANCARIA', '**** **** **** 8205', '2028-08-29', 'CREDITO', NULL, NULL),
    (4, 'Carlos Vargas', 'Plin', 'carlos-plin', TRUE, 'BILLETERA_DIGITAL', NULL, NULL, NULL, '**** 1145', TRUE),
    (6, 'Sofía Torres', 'Interbank', 'sofia-card', TRUE, 'TARJETA_BANCARIA', '**** **** **** 3126', '2029-11-15', 'DEBITO', NULL, NULL),
    (7, 'Diego Castro', 'Yape', 'diego-yape', TRUE, 'BILLETERA_DIGITAL', NULL, NULL, NULL, '**** 6648', TRUE),
    (8, 'Lucía Ramírez', 'Mastercard', 'lucia-master', TRUE, 'TARJETA_BANCARIA', '**** **** **** 9872', '2029-03-18', 'CREDITO', NULL, NULL);

INSERT INTO PEDIDO (
    id_usuario,
    total,
    cantidad_items,
    fecha_creacion,
    id_direccion_envio,
    estado,
    codigo_seguimiento,
    fecha_entrega_estimada
) VALUES
    (1, 70.00, 2, '2025-04-01 10:00:00', 1, 'EN_ALMACEN', 'TRK-ABCD1234', '2025-04-04 18:00:00'),
    (2, 120.00, 1, '2025-04-10 15:20:00', 2, 'EN_CAMINO', 'TRK-WXYZ9876', '2025-04-14 12:00:00'),
    (3, 223.00, 3, '2025-04-12 09:40:00', 4, 'EN_ALMACEN', 'TRK-QWER4567', '2025-04-16 10:00:00'),
    (4, 90.00, 1, '2025-04-18 12:20:00', 5, 'ENTREGADO', 'TRK-ASDF7891', '2025-04-21 18:30:00'),
    (6, 100.00, 2, '2025-05-01 08:35:00', 7, 'EN_CAMINO', 'TRK-ZXCV1234', '2025-05-05 14:10:00'),
    (7, 60.00, 1, '2025-05-03 16:45:00', 8, 'EN_ALMACEN', 'TRK-POIU9876', '2025-05-07 09:00:00'),
    (8, 110.00, 1, '2025-05-05 11:15:00', 9, 'EN_ALMACEN', 'TRK-LKJH4568', '2025-05-09 17:00:00'),
    (1, 103.00, 2, '2025-05-08 13:10:00', 3, 'EN_CAMINO', 'TRK-MNBV6543', '2025-05-12 11:25:00');

INSERT INTO ITEM_PEDIDO (
    id_pedido,
    id_libro,
    cantidad,
    precio_unitario,
    sub_total
) VALUES
    (1, 1, 1, 35.00, 35.00),
    (1, 2, 1, 35.00, 35.00),
    (2, 2, 1, 120.00, 120.00),
    (3, 5, 1, 95.00, 95.00),
    (3, 6, 1, 68.00, 68.00),
    (3, 7, 1, 60.00, 60.00),
    (4, 8, 1, 90.00, 90.00),
    (5, 9, 1, 58.00, 58.00),
    (5, 10, 1, 42.00, 42.00),
    (6, 7, 1, 60.00, 60.00),
    (7, 11, 1, 110.00, 110.00),
    (8, 1, 1, 35.00, 35.00),
    (8, 6, 1, 68.00, 68.00);

INSERT INTO PAGO (
    id_pedido,
    id_metodo_pago,
    monto,
    transaccion_id,
    fecha_pago
) VALUES
    (1, 1, 70.00, 'TXN-ABC12345', '2025-04-01 10:05:00'),
    (2, 2, 120.00, 'TXN-XYZ98765', '2025-04-10 15:35:00'),
    (3, 4, 223.00, 'TXN-DEF45678', '2025-04-12 09:45:00'),
    (4, 5, 90.00, 'TXN-GHI78912', '2025-04-18 12:25:00'),
    (5, 6, 100.00, 'TXN-JKL34567', '2025-05-01 08:40:00'),
    (6, 7, 60.00, 'TXN-MNO67890', '2025-05-03 16:50:00'),
    (7, 8, 110.00, 'TXN-PQR12345', '2025-05-05 11:20:00'),
    (8, 1, 103.00, 'TXN-STU98765', '2025-05-08 13:15:00');

INSERT INTO LIBRO_GUARDADO (
    id_usuario,
    id_libro,
    tipo_lista,
    fecha_creacion
) VALUES
    (1, 2, 'DESEADO', '2025-05-10 10:00:00'),
    (1, 2, 'FAVORITO', '2025-05-10 10:05:00'),
    (1, 7, 'FAVORITO', '2025-05-11 11:30:00'),
    (2, 7, 'DESEADO', '2025-05-12 09:20:00'),
    (3, 6, 'FAVORITO', '2025-05-13 16:45:00');

INSERT INTO SEGUIMIENTO (
    id_seguidor,
    id_seguido,
    fecha_creacion
) VALUES
    (1, 2, '2025-05-14 08:30:00'),
    (2, 1, '2025-05-14 09:00:00'),
    (3, 1, '2025-05-15 10:15:00'),
    (6, 3, '2025-05-16 12:40:00');

-- Los datos de prueba se atribuyen al correo del usuario o del administrador.
UPDATE USUARIO SET usuario_creacion = email;
UPDATE DIRECCION_ENVIO D INNER JOIN USUARIO U ON D.id_usuario = U.id
SET D.usuario_creacion = U.email;
UPDATE CATEGORIA SET usuario_creacion = 'admin@mail.com';
UPDATE LIBRO SET usuario_creacion = 'admin@mail.com';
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
UPDATE LIBRO_GUARDADO LG INNER JOIN USUARIO U ON LG.id_usuario = U.id
SET LG.usuario_creacion = U.email;
UPDATE SEGUIMIENTO S INNER JOIN USUARIO U ON S.id_seguidor = U.id
SET S.usuario_creacion = U.email;
