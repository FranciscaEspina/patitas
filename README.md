# Patitas Felices — Backend (Spring Boot)

API REST de una tienda de mascotas con **8 entidades, cada una con CRUD completo**, autenticación **JWT con roles** y documentación en **Swagger**.
Stack: Spring Boot 4.1.2 · Java 21 · Maven · Spring Data JPA · Spring Security · H2 (archivo) · springdoc 3.2.0.

## Cómo ejecutarlo

Requisitos: **JDK 21**. No hace falta instalar Maven (se incluye el wrapper, Maven 3.9.11).

```bash
# Windows
mvnw.cmd spring-boot:run
# Linux / Mac
./mvnw spring-boot:run
```

Queda en `http://localhost:8081`.

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8081/swagger-ui.html |
| Consola H2 | http://localhost:8081/h2-console |

**Conexión a la consola H2:** Driver `org.h2.Driver` · JDBC URL `jdbc:h2:file:./data/patitas` · Usuario `sa` · Contraseña vacía.
La base se guarda en la carpeta `data/` (se conserva al reiniciar). Para empezar de cero: detener la app y borrar `data/`.

## Usuarios de demostración

| Rol | Correo | Contraseña |
|---|---|---|
| ADMINISTRADOR | admin@duoc.cl | admin123 |
| VENDEDOR | vendedor@duoc.cl | vend123 |
| CLIENTE | cliente@duoc.cl | cli123 |

## Las 8 entidades y su CRUD

| # | Entidad | Tabla H2 | Ruta base | Lectura | Escritura (POST / PUT / DELETE) |
|---|---|---|---|---|---|
| 1 | Usuario | `USUARIOS` | `/api/usuarios` | ADMINISTRADOR, VENDEDOR | ADMINISTRADOR |
| 2 | Categoría | `CATEGORIAS` | `/api/categorias` | Pública | ADMINISTRADOR |
| 3 | Marca | `MARCAS` | `/api/marcas` | Pública | ADMINISTRADOR |
| 4 | Proveedor | `PROVEEDORES` | `/api/proveedores` | ADMINISTRADOR, VENDEDOR | ADMINISTRADOR |
| 5 | Producto | `PRODUCTOS` | `/api/productos` | Pública | ADMINISTRADOR |
| 6 | Cupón | `CUPONES` | `/api/cupones` | ADMINISTRADOR, VENDEDOR (validar: público) | ADMINISTRADOR |
| 7 | Orden (+ detalle) | `ORDENES`, `DETALLES_ORDEN` | `/api/ordenes` | Personal o dueño | Crear: público · Editar: ADMINISTRADOR, VENDEDOR · Eliminar: ADMINISTRADOR |
| 8 | Reseña | `RESENAS` | `/api/resenas` | Pública | Usuario con sesión (autor o ADMINISTRADOR) |

Cada ruta base expone: `GET /` (listar) · `GET /{id}` (obtener) · `POST /` (crear) · `PUT /{id}` (actualizar) · `DELETE /{id}` (eliminar).
Además: `/api/auth/*` (registro, login, refresh, logout, me), `GET /api/productos/criticos`, `GET /api/cupones/validar/{codigo}`, `GET /api/ordenes/mis-ordenes`.

### Relaciones
`Categoria 1—N Producto` · `Marca 1—N Producto` · `Proveedor 1—N Producto` · `Usuario 1—N Orden` · `Orden 1—N DetalleOrden N—1 Producto` · `Producto 1—N Resena N—1 Usuario`

### Lógica de negocio
- **Crear orden:** une ítems repetidos, valida stock, calcula precios y total desde la base de datos (no confía en el frontend), aplica el **cupón** si es válido (activo, no vencido, con usos disponibles), descuenta stock y guarda la orden. Todo en una transacción.
- **Cambiar estado de una orden** (PAGADA → PREPARANDO → ENVIADA → ENTREGADA o CANCELADA): al **cancelar** se devuelve el stock; una orden cancelada no se reactiva.
- **Reseñas:** una por usuario y producto; solo el autor o un administrador pueden editarla o eliminarla.
- **Registro público:** siempre crea usuarios con rol CLIENTE. Contraseñas con BCrypt.
- **Eliminaciones protegidas:** no se puede eliminar una categoría, marca o proveedor con productos asociados (409).

## Datos iniciales (se cargan al primer arranque)
3 usuarios · 4 categorías · 4 marcas · 3 proveedores · 6 productos (uno con stock crítico) · 3 cupones · 1 orden con 2 ítems · 2 reseñas.

## Ver los datos en H2

```sql
SELECT * FROM USUARIOS;
SELECT * FROM CATEGORIAS;
SELECT * FROM MARCAS;
SELECT * FROM PROVEEDORES;
SELECT * FROM PRODUCTOS;
SELECT * FROM CUPONES;
SELECT * FROM ORDENES;
SELECT * FROM DETALLES_ORDEN;
SELECT * FROM RESENAS;
```

## Autenticación JWT
1. `POST /api/auth/login` entrega `accessToken` (15 min) y `refreshToken` (7 días, rotativo).
2. Cada petición protegida envía `Authorization: Bearer <accessToken>`.
3. `JwtAuthFilter` valida la firma y el vencimiento y carga el rol actual desde la base de datos → 401 sin token, 403 sin permiso.
4. `POST /api/auth/refresh` renueva el token; `POST /api/auth/logout` invalida el refresh token.

**Probar en Swagger:** login → copiar `accessToken` → botón **Authorize** → pegar el token.

## Configuración (`application.properties`)
| Propiedad | Descripción |
|---|---|
| `server.port` | Puerto del backend (8081) |
| `app.jwt.secret` | Clave del JWT. En producción definir `JWT_SECRET` (mínimo 32 caracteres) |
| `app.cors.allowed-origins` | Orígenes del frontend (variable `CORS_ORIGINS`) |
