# Patitas Felices — Frontend (React)

Tienda de mascotas en React + Bootstrap que consume el backend Spring Boot (`patitas-backend`).

## Cómo ejecutarlo
1. Levanta primero el backend (`mvnw spring-boot:run`, queda en el puerto 8081).
2. En esta carpeta:
   ```
   npm install
   npm run dev
   ```
3. Abre http://localhost:5173

La URL de la API está en el archivo `.env` (`VITE_API_URL=http://localhost:8081/api`).

## Usuarios de prueba
- Administrador: admin@duoc.cl / admin123
- Vendedor: vendedor@duoc.cl / vend123
- Cliente: cliente@duoc.cl / cli123

## Pantallas CRUD del panel (`/admin/...`)
| Entidad | Pantalla |
|---|---|
| Productos | `/admin/productos` + formulario `/admin/producto-form` |
| Categorías | `/admin/categorias` |
| Marcas | `/admin/marcas` |
| Proveedores | `/admin/proveedores` |
| Cupones | `/admin/cupones` |
| Órdenes | `/admin/ordenes` (cambiar estado y eliminar) |
| Reseñas | `/admin/resenas` (y en el detalle de cada producto) |
| Usuarios | `/admin/usuarios` + formulario `/admin/usuarios/nuevo` y `/editar/:id` |

Categorías, Marcas, Proveedores y Cupones usan un único componente reutilizable: `src/components/CrudAdmin.jsx`.

## Estructura
- `src/services/` : llamadas a la API (axios, token JWT, renovación automática)
- `src/context/` : sesión de usuario (AuthProvider)
- `src/components/RutaProtegida.jsx` : acceso por rol
- `src/pages/` : tienda pública · `src/admin/` : panel de administración
