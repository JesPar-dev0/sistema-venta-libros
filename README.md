# Sistema de venta de libros (BookShop)

Backend en Java y MySQL de una tienda de libros en línea: catálogo, carrito, pago, pedidos, comprobantes y reportes para el administrador.

Proyecto universitario en equipo de 6 (PUCP, 2026). Este repositorio tiene el backend; el frontend se hizo aparte.

![Modelo de datos](docs/modelo-datos.svg)

## Mi parte

- **El pago y la compra.** Una compra solo se confirma si el pago pasa. `CompraBusiness` registra el pedido, descuenta el stock y guarda el pago en una sola transacción: si el pago se rechaza, no queda nada a medias y el cliente puede intentarlo de nuevo. El pago es simulado (`PagoSimulado`) y se rechaza con una probabilidad configurable, 10 % por defecto, para probar ese caso.
- **Las consultas SQL de los reportes.** Pedidos por período, clientes que más gastaron en un período y el listado paginado de usuarios. Con eso `ReporteBusiness` arma el ranking de libros por monto vendido y el de clientes por monto gastado en el mes, con su categoría favorita.

En el diagrama, las tablas en azul son las que usan esas dos partes. Se genera desde el DDL real con `python3 docs/generar_er.py`.

<details>
<summary>Archivos de mi parte</summary>

- `Business/src/main/java/me/Business/venta/PagoSimulado.java`
- `Business/src/main/java/me/Business/venta/CompraBusiness.java`
- `DAO/src/main/java/me/DAO/venta/PagoDAOImpl.java`
- `DAO/src/main/java/me/DAO/venta/PedidoDAOImpl.java`
- `DAO/src/main/java/me/DAO/usuario/UsuarioDAOImpl.java`
- `Business/src/main/java/me/Business/reporte/ReporteBusiness.java`

</details>

## Cómo correrlo

Necesitas JDK 21, Maven y MySQL 8.

1. Crea un esquema y ejecuta `DAO/src/main/resources/DDL.sql` (y `registers.sql` si quieres datos de prueba).
2. Copia la configuración de ejemplo y pon tus datos de conexión:

   ```bash
   cp DBManager/src/main/resources/db.properties.example DBManager/src/main/resources/db.properties
   ```

3. Compila:

   ```bash
   mvn clean install
   ```

Los `db.properties` están en el `.gitignore` y no se suben.

<details>
<summary>Funcionalidades</summary>

Tomadas de `Requirements.txt`:

| Código | Funcionalidad |
|---|---|
| RF01 | Registro, inicio y cierre de sesión con rol de administrador o cliente |
| RF02 | Edición de perfil, direcciones de envío y métodos de pago guardados |
| RF03 | Historial de pedidos con estado de envío simulado y comprobante en PDF |
| RF04, RF05 | Catálogo, detalle de libro, búsqueda y filtros por nombre, categoría, precio y autor |
| RF06 | Carrito de compras con resumen antes del pago |
| RF07 | Mantenimiento del catálogo, inventario y acceso a reportes (administrador) |
| RF08 | Reseñas con puntuación en estrellas |
| RF09, RF10, RF11 | Sugerencias por carrito, por historial de compras y más vendidos |
| RF12, RF13 | Pago simulado y registro del pedido con descuento de stock |
| RF14 | Comprobante de compra con código QR |
| RF15, RF16 | Reportes de productos por monto vendido y de usuarios por monto gastado |
| RF17, RF18 | Seguir usuarios y listas de libros deseados y favoritos |

</details>

<details>
<summary>Tecnologías y estructura</summary>

- Java 21
- Maven (proyecto multimódulo)
- MySQL 8 (driver `mysql-connector-j`)
- JasperReports para los comprobantes en PDF
- JUnit 5, Mockito y H2 para pruebas

```
BookShop
├── Model       Clases del dominio: Usuario, Libro, Pedido, Pago, Carrito, etc.
├── DBManager   Conexión a MySQL y manejo de transacciones (TransactionContext)
├── DAO         Acceso a datos con JDBC y scripts SQL (DDL.sql, registers.sql, migraciones)
├── Business    Reglas de negocio: usuarios, catálogo, venta, pago, reportes y sugerencias
└── App         Programa de consola para probar el modelo
```

Para las pruebas de `DBManager` copia también `DBManager/src/test/resources/db.properties.example` como `db.properties` en la misma carpeta. Esas pruebas usan un driver falso y no se conectan a ninguna base.

</details>
