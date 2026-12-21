# Sistema de venta de libros (BookShop)

Backend en Java de una tienda de libros en línea. Lo desarrollamos en equipo de 6 personas para el curso Programación 3 de la PUCP (ciclo 2026-2).

El sistema cubre el registro de usuarios por roles (administrador y cliente), el catálogo con búsqueda y filtros, el carrito, un pago simulado, el registro del pedido, comprobantes y reportes para el administrador. También tiene sugerencias de libros y una parte social para seguir a otros usuarios y ver sus listas.

## Mi parte

- **Módulo de pago.** La compra se confirma solo si el pago simulado pasa. `PagoSimulado` rechaza el pago con una probabilidad configurable (10 % por defecto) y `CompraBusiness` registra el pedido, descuenta el stock y guarda el pago (y el método de pago si es nuevo) dentro de una misma operación de negocio. Si el pago falla, no se guarda nada y el usuario puede volver a intentarlo.
- **Consultas SQL de usuarios y ventas en MySQL.** Son las consultas de las que salen los reportes: pedidos por período (`PedidoDAOImpl.listarPorPeriodo`), usuarios con más gasto en un período (`UsuarioDAOImpl.listarMejores`) y el listado paginado de usuarios. Con esos datos `ReporteBusiness` arma el reporte de productos ordenado por monto vendido y el reporte de usuarios ordenado por monto gastado en el mes, con su categoría más comprada.

Archivos principales:

- `Business/src/main/java/me/Business/venta/PagoSimulado.java`
- `Business/src/main/java/me/Business/venta/CompraBusiness.java`
- `DAO/src/main/java/me/DAO/venta/PagoDAOImpl.java`
- `DAO/src/main/java/me/DAO/venta/PedidoDAOImpl.java`
- `DAO/src/main/java/me/DAO/usuario/UsuarioDAOImpl.java`
- `Business/src/main/java/me/Business/reporte/ReporteBusiness.java`

## Funcionalidades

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

## Tecnologías

- Java 21
- Maven (proyecto multimódulo)
- MySQL 8 (driver `mysql-connector-j`)
- JasperReports para los comprobantes en PDF
- JUnit 5, Mockito y H2 para pruebas

## Estructura

```
BookShop
├── Model       Clases del dominio: Usuario, Libro, Pedido, Pago, Carrito, etc.
├── DBManager   Conexión a MySQL y manejo de transacciones (TransactionContext)
├── DAO         Acceso a datos con JDBC y scripts SQL (DDL.sql, registers.sql, migraciones)
├── Business    Reglas de negocio: usuarios, catálogo, venta, pago, reportes y sugerencias
└── App         Programa de consola para probar el modelo
```

## Cómo compilar

Necesitas JDK 21 y Maven.

```bash
mvn clean install
```

## Configurar la base de datos

1. Crea un esquema en MySQL y ejecuta `DAO/src/main/resources/DDL.sql`. Si quieres datos de prueba, ejecuta luego `registers.sql`.
2. Copia el archivo de ejemplo y pon tus datos de conexión:

   ```bash
   cp DBManager/src/main/resources/db.properties.example DBManager/src/main/resources/db.properties
   ```

3. Para las pruebas de `DBManager` copia también `DBManager/src/test/resources/db.properties.example` como `db.properties` en la misma carpeta. Esas pruebas usan un driver falso y no se conectan a ninguna base.

Los archivos `db.properties` están en el `.gitignore` y no se suben al repositorio.

## Equipo

Proyecto grupal del curso Programación 3, PUCP 2026-2. Este repositorio contiene el backend; el frontend se hizo por separado.
